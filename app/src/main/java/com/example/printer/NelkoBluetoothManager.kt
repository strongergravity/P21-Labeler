package com.example.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.BluetoothSocket
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.model.BluetoothPrinterDevice
import com.example.model.ConnectionStatus
import com.example.model.LabelDraft
import com.example.model.PrinterSettings
import com.example.model.PrinterState
import com.example.model.TransportType
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.ConcurrentHashMap

class NelkoBluetoothManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val ioMutex = Mutex()

    private val bluetoothManager: BluetoothManager? =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
    private val bluetoothAdapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val _printerState = MutableStateFlow(PrinterState())
    val printerState: StateFlow<PrinterState> = _printerState.asStateFlow()

    private val _pairedDevices = MutableStateFlow<List<BluetoothPrinterDevice>>(emptyList())
    val pairedDevices: StateFlow<List<BluetoothPrinterDevice>> = _pairedDevices.asStateFlow()

    private val _discoveredDevices = MutableStateFlow<List<BluetoothPrinterDevice>>(emptyList())
    val discoveredDevices: StateFlow<List<BluetoothPrinterDevice>> = _discoveredDevices.asStateFlow()

    private val discoveredMap = ConcurrentHashMap<String, BluetoothPrinterDevice>()

    // Active SPP resources
    private var sppSocket: BluetoothSocket? = null
    private var sppInput: InputStream? = null
    private var sppOutput: OutputStream? = null
    private var sppReaderJob: Job? = null

    // Active BLE GATT resources
    private var bluetoothGatt: BluetoothGatt? = null
    private var bleWriteChar: BluetoothGattCharacteristic? = null
    private var bleWriteDeferred: CompletableDeferred<Boolean>? = null
    private var bleMtu: Int = 20

    private var scanJob: Job? = null
    private var classicReceiverRegistered = false

    private val classicDiscoveryReceiver = object : BroadcastReceiver() {
        @SuppressLint("MissingPermission")
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == BluetoothDevice.ACTION_FOUND) {
                val device: BluetoothDevice? =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                    }
                device?.let { recordDiscoveredDevice(it) }
            }
        }
    }

    private val leScanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(callbackType: Int, result: ScanResult?) {
            result?.device?.let { recordDiscoveredDevice(it) }
        }
    }

    fun requiredPermissions(): Array<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.BLUETOOTH_SCAN
            )
        } else {
            arrayOf(
                Manifest.permission.BLUETOOTH,
                Manifest.permission.BLUETOOTH_ADMIN,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        }
    }

    fun hasRequiredPermissions(): Boolean {
        return requiredPermissions().all { perm ->
            ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun isBluetoothAvailable(): Boolean = bluetoothAdapter != null

    fun isBluetoothEnabled(): Boolean = bluetoothAdapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        if (!hasRequiredPermissions() || bluetoothAdapter == null) {
            _pairedDevices.value = emptyList()
            return
        }
        val bonded = try {
            bluetoothAdapter.bondedDevices.orEmpty()
        } catch (_: SecurityException) {
            emptySet()
        }
        _pairedDevices.value = bonded
            .map { toDeviceModel(it, isPaired = true) }
            .sortedWith(compareByDescending<BluetoothPrinterDevice> { it.isLikelyNelko }.thenBy { it.name })
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (!hasRequiredPermissions() || !isBluetoothEnabled()) {
            _printerState.update {
                it.copy(statusMessage = "Enable Bluetooth and grant permissions before scanning.")
            }
            return
        }

        stopScan()
        discoveredMap.clear()
        _discoveredDevices.value = emptyList()
        _printerState.update { it.copy(isScanning = true, statusMessage = "Scanning for nearby printers…") }

        try {
            if (!classicReceiverRegistered) {
                context.registerReceiver(classicDiscoveryReceiver, IntentFilter(BluetoothDevice.ACTION_FOUND))
                classicReceiverRegistered = true
            }
            bluetoothAdapter?.startDiscovery()
        } catch (_: SecurityException) {
        }

        try {
            bluetoothAdapter?.bluetoothLeScanner?.startScan(leScanCallback)
        } catch (_: SecurityException) {
        }

        scanJob = scope.launch {
            delay(12_000L)
            stopScan()
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        scanJob?.cancel()
        scanJob = null
        try {
            if (hasRequiredPermissions()) {
                bluetoothAdapter?.cancelDiscovery()
                bluetoothAdapter?.bluetoothLeScanner?.stopScan(leScanCallback)
            }
        } catch (_: SecurityException) {
        }
        if (classicReceiverRegistered) {
            runCatching { context.unregisterReceiver(classicDiscoveryReceiver) }
            classicReceiverRegistered = false
        }
        _printerState.update { it.copy(isScanning = false) }
    }

    @SuppressLint("MissingPermission")
    suspend fun connect(
        address: String,
        fallbackName: String? = null,
        preference: TransportType = TransportType.AUTO
    ): Boolean = withContext(Dispatchers.IO) {
        if (!hasRequiredPermissions()) {
            _printerState.update {
                it.copy(
                    status = ConnectionStatus.ERROR,
                    statusMessage = "Bluetooth permission is required to connect."
                )
            }
            return@withContext false
        }
        val adapter = bluetoothAdapter
        if (adapter == null || !adapter.isEnabled) {
            _printerState.update {
                it.copy(
                    status = ConnectionStatus.ERROR,
                    statusMessage = "Bluetooth is turned off."
                )
            }
            return@withContext false
        }

        stopScan()
        disconnectInternal()

        val remoteDevice = try {
            adapter.getRemoteDevice(address)
        } catch (_: IllegalArgumentException) {
            _printerState.update {
                it.copy(status = ConnectionStatus.ERROR, statusMessage = "Invalid Bluetooth address.")
            }
            return@withContext false
        }

        val deviceModel = toDeviceModel(
            remoteDevice,
            isPaired = remoteDevice.bondState == BluetoothDevice.BOND_BONDED,
            fallbackName = fallbackName
        )

        _printerState.update {
            it.copy(
                status = ConnectionStatus.CONNECTING,
                connectedDevice = deviceModel,
                batteryPercent = null,
                statusMessage = "Connecting to ${deviceModel.name}…"
            )
        }

        val connected = when (preference) {
            TransportType.SPP_CLASSIC -> connectSpp(remoteDevice, deviceModel)
            TransportType.BLE_GATT -> connectBle(remoteDevice, deviceModel)
            TransportType.AUTO -> connectSpp(remoteDevice, deviceModel) || connectBle(remoteDevice, deviceModel)
        }

        if (connected) {
            refreshBattery()
        } else {
            _printerState.update {
                it.copy(
                    status = ConnectionStatus.ERROR,
                    connectedDevice = null,
                    transportUsed = null,
                    statusMessage = "Could not connect to ${deviceModel.name}. Ensure the P21 is powered on."
                )
            }
        }
        connected
    }

    suspend fun refreshBattery() {
        val state = _printerState.value
        if (state.status != ConnectionStatus.CONNECTED) return
        sendRawCommand(NelkoP21Protocol.buildBatteryQuery())
    }

    suspend fun alignAndFeedRoll(settings: PrinterSettings): Result<Unit> = withContext(Dispatchers.IO) {
        if (_printerState.value.status != ConnectionStatus.CONNECTED) {
            return@withContext Result.failure(IllegalStateException("Printer is not connected."))
        }
        val payload = NelkoP21Protocol.buildAlignAndFeedCommand(
            gapMm = settings.gapMm,
            feedOffsetMm = settings.feedOffsetMm
        )
        val ok = sendRawCommand(payload)
        if (ok) {
            _printerState.update { it.copy(statusMessage = "Label roll aligned and fed to next gap.") }
            Result.success(Unit)
        } else {
            Result.failure(IOException("Failed to send feed command to printer."))
        }
    }

    suspend fun printLabel(draft: LabelDraft, settings: PrinterSettings): Result<Unit> =
        withContext(Dispatchers.IO) {
            if (_printerState.value.status != ConnectionStatus.CONNECTED) {
                return@withContext Result.failure(IllegalStateException("Connect to Nelko P21 before printing."))
            }

            _printerState.update { it.copy(isPrinting = true, statusMessage = "Rendering 14×40mm label…") }
            return@withContext try {
                val bitmap = LabelBitmapRenderer.renderLandscapeBitmap(context, draft)
                val packedBytes = LabelBitmapRenderer.encodeForNelkoP21(bitmap)
                bitmap.recycle()

                val payload = NelkoP21Protocol.buildPrintBitmapCommand(
                    bitmapBytes = packedBytes,
                    widthBytes = NelkoP21Protocol.HEAD_WIDTH_BYTES,
                    heightDots = NelkoP21Protocol.LABEL_LENGTH_DOTS,
                    density = settings.density,
                    gapMm = settings.gapMm,
                    feedOffsetMm = settings.feedOffsetMm
                )

                val sent = sendRawCommand(payload)
                if (sent) {
                    _printerState.update {
                        it.copy(
                            isPrinting = false,
                            statusMessage = "Printed label and advanced roll."
                        )
                    }
                    // Refresh battery shortly after print job
                    delay(400)
                    refreshBattery()
                    Result.success(Unit)
                } else {
                    _printerState.update {
                        it.copy(isPrinting = false, statusMessage = "Failed sending print data.")
                    }
                    Result.failure(IOException("Transmission failed."))
                }
            } catch (t: Throwable) {
                _printerState.update {
                    it.copy(isPrinting = false, statusMessage = t.message ?: "Print error")
                }
                Result.failure(t)
            }
        }

    fun disconnect() {
        scope.launch {
            disconnectInternal()
            _printerState.update {
                PrinterState(
                    status = ConnectionStatus.DISCONNECTED,
                    statusMessage = "Disconnected"
                )
            }
        }
    }

    private suspend fun disconnectInternal() {
        ioMutex.withLock {
            sppReaderJob?.cancel()
            sppReaderJob = null
            runCatching { sppInput?.close() }
            runCatching { sppOutput?.close() }
            runCatching { sppSocket?.close() }
            sppInput = null
            sppOutput = null
            sppSocket = null

            runCatching {
                if (hasRequiredPermissions()) {
                    bluetoothGatt?.disconnect()
                    bluetoothGatt?.close()
                }
            }
            bluetoothGatt = null
            bleWriteChar = null
            bleWriteDeferred?.cancel()
            bleWriteDeferred = null
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun connectSpp(
        device: BluetoothDevice,
        model: BluetoothPrinterDevice
    ): Boolean {
        val socket = try {
            device.createRfcommSocketToServiceRecord(NelkoP21Protocol.SPP_UUID)
        } catch (_: Throwable) {
            null
        } ?: return false

        return try {
            socket.connect()
            sppSocket = socket
            sppInput = socket.inputStream
            sppOutput = socket.outputStream
            startSppReader(socket.inputStream)
            _printerState.update {
                it.copy(
                    status = ConnectionStatus.CONNECTED,
                    connectedDevice = model,
                    transportUsed = TransportType.SPP_CLASSIC,
                    statusMessage = "Connected via SPP to ${model.name}"
                )
            }
            true
        } catch (_: Throwable) {
            runCatching { socket.close() }
            // Fallback to reflection RFCOMM channel 1 used by some P21 units
            try {
                val method = device.javaClass.getMethod("createRfcommSocket", Int::class.javaPrimitiveType)
                val fallbackSocket = method.invoke(device, 1) as BluetoothSocket
                fallbackSocket.connect()
                sppSocket = fallbackSocket
                sppInput = fallbackSocket.inputStream
                sppOutput = fallbackSocket.outputStream
                startSppReader(fallbackSocket.inputStream)
                _printerState.update {
                    it.copy(
                        status = ConnectionStatus.CONNECTED,
                        connectedDevice = model,
                        transportUsed = TransportType.SPP_CLASSIC,
                        statusMessage = "Connected via RFCOMM to ${model.name}"
                    )
                }
                true
            } catch (_: Throwable) {
                false
            }
        }
    }

    private fun startSppReader(input: InputStream) {
        sppReaderJob?.cancel()
        sppReaderJob = scope.launch {
            val buffer = ByteArray(256)
            while (true) {
                try {
                    val count = input.read(buffer)
                    if (count <= 0) break
                    val frame = buffer.copyOfRange(0, count)
                    NelkoP21Protocol.parseBatteryResponse(frame)?.let { pct ->
                        _printerState.update { it.copy(batteryPercent = pct) }
                    }
                } catch (_: IOException) {
                    if (_printerState.value.status == ConnectionStatus.CONNECTED) {
                        _printerState.update {
                            it.copy(
                                status = ConnectionStatus.DISCONNECTED,
                                connectedDevice = null,
                                batteryPercent = null,
                                transportUsed = null,
                                statusMessage = "Printer connection lost."
                            )
                        }
                    }
                    break
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun connectBle(
        device: BluetoothDevice,
        model: BluetoothPrinterDevice
    ): Boolean {
        val readyDeferred = CompletableDeferred<Boolean>()

        val callback = object : BluetoothGattCallback() {
            override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
                if (newState == BluetoothProfile.STATE_CONNECTED && status == BluetoothGatt.GATT_SUCCESS) {
                    gatt.requestMtu(185)
                    gatt.discoverServices()
                } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                    if (!readyDeferred.isCompleted) {
                        readyDeferred.complete(false)
                    } else if (_printerState.value.status == ConnectionStatus.CONNECTED) {
                        _printerState.update {
                            it.copy(
                                status = ConnectionStatus.DISCONNECTED,
                                connectedDevice = null,
                                batteryPercent = null,
                                transportUsed = null,
                                statusMessage = "BLE printer disconnected."
                            )
                        }
                    }
                }
            }

            override fun onMtuChanged(gatt: BluetoothGatt, mtu: Int, status: Int) {
                if (status == BluetoothGatt.GATT_SUCCESS) {
                    bleMtu = (mtu - 3).coerceIn(20, 180)
                }
            }

            override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
                if (status != BluetoothGatt.GATT_SUCCESS) {
                    readyDeferred.complete(false)
                    return
                }
                val service = gatt.getService(NelkoP21Protocol.BLE_SERVICE_UUID)
                val write = service?.getCharacteristic(NelkoP21Protocol.BLE_WRITE_UUID)
                val notify = service?.getCharacteristic(NelkoP21Protocol.BLE_NOTIFY_UUID)
                val flow = service?.getCharacteristic(NelkoP21Protocol.BLE_FLOW_UUID)

                if (write == null) {
                    readyDeferred.complete(false)
                    return
                }

                bleWriteChar = write
                enableNotification(gatt, notify)
                enableNotification(gatt, flow)
                readyDeferred.complete(true)
            }

            override fun onCharacteristicWrite(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                status: Int
            ) {
                bleWriteDeferred?.complete(status == BluetoothGatt.GATT_SUCCESS)
            }

            @Deprecated("Deprecated in API 33")
            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic
            ) {
                @Suppress("DEPRECATION")
                val data = characteristic.value ?: return
                NelkoP21Protocol.parseBatteryResponse(data)?.let { pct ->
                    _printerState.update { it.copy(batteryPercent = pct) }
                }
            }

            override fun onCharacteristicChanged(
                gatt: BluetoothGatt,
                characteristic: BluetoothGattCharacteristic,
                value: ByteArray
            ) {
                NelkoP21Protocol.parseBatteryResponse(value)?.let { pct ->
                    _printerState.update { it.copy(batteryPercent = pct) }
                }
            }
        }

        val gatt = device.connectGatt(context, false, callback, BluetoothDevice.TRANSPORT_LE)
        bluetoothGatt = gatt

        val ok = withTimeoutOrNull(10_000L) { readyDeferred.await() } == true
        if (ok) {
            _printerState.update {
                it.copy(
                    status = ConnectionStatus.CONNECTED,
                    connectedDevice = model,
                    transportUsed = TransportType.BLE_GATT,
                    statusMessage = "Connected via BLE to ${model.name}"
                )
            }
        } else {
            runCatching {
                gatt.disconnect()
                gatt.close()
            }
            bluetoothGatt = null
            bleWriteChar = null
        }
        return ok
    }

    @SuppressLint("MissingPermission")
    private fun enableNotification(gatt: BluetoothGatt, char: BluetoothGattCharacteristic?) {
        if (char == null) return
        gatt.setCharacteristicNotification(char, true)
        val descriptor = char.getDescriptor(NelkoP21Protocol.CCCD_UUID) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            gatt.writeDescriptor(descriptor, BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
        } else {
            @Suppress("DEPRECATION")
            descriptor.value = BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
            @Suppress("DEPRECATION")
            gatt.writeDescriptor(descriptor)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun sendRawCommand(payload: ByteArray): Boolean = ioMutex.withLock {
        val output = sppOutput
        if (output != null) {
            return@withLock try {
                // Chunk writes gently so thermal buffer never overflows
                var offset = 0
                val chunkSize = 512
                while (offset < payload.size) {
                    val len = minOf(chunkSize, payload.size - offset)
                    output.write(payload, offset, len)
                    output.flush()
                    offset += len
                    if (offset < payload.size) delay(12)
                }
                true
            } catch (_: IOException) {
                false
            }
        }

        val gatt = bluetoothGatt
        val writeChar = bleWriteChar
        if (gatt != null && writeChar != null) {
            var offset = 0
            while (offset < payload.size) {
                val len = minOf(bleMtu, payload.size - offset)
                val chunk = payload.copyOfRange(offset, offset + len)
                val ack = CompletableDeferred<Boolean>()
                bleWriteDeferred = ack

                val initiated = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    gatt.writeCharacteristic(
                        writeChar,
                        chunk,
                        BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                    ) == BluetoothGatt.GATT_SUCCESS
                } else {
                    @Suppress("DEPRECATION")
                    writeChar.writeType = BluetoothGattCharacteristic.WRITE_TYPE_DEFAULT
                    @Suppress("DEPRECATION")
                    writeChar.value = chunk
                    @Suppress("DEPRECATION")
                    gatt.writeCharacteristic(writeChar)
                }

                if (!initiated) return@withLock false
                val ok = withTimeoutOrNull(2_000L) { ack.await() } == true
                if (!ok) return@withLock false
                offset += len
                delay(6)
            }
            return@withLock true
        }

        false
    }

    @SuppressLint("MissingPermission")
    private fun recordDiscoveredDevice(device: BluetoothDevice) {
        val model = toDeviceModel(
            device,
            isPaired = device.bondState == BluetoothDevice.BOND_BONDED
        )
        // Skip unnamed BLE beacons unless they match Nelko
        if (model.name == "Unknown Device" && !model.isLikelyNelko) return
        discoveredMap[model.address] = model
        _discoveredDevices.value = discoveredMap.values
            .sortedWith(compareByDescending<BluetoothPrinterDevice> { it.isLikelyNelko }.thenBy { it.name })
    }

    @SuppressLint("MissingPermission")
    private fun toDeviceModel(
        device: BluetoothDevice,
        isPaired: Boolean,
        fallbackName: String? = null
    ): BluetoothPrinterDevice {
        val rawName = try {
            device.name
        } catch (_: SecurityException) {
            null
        }
        val resolvedName = rawName?.takeIf { it.isNotBlank() }
            ?: fallbackName?.takeIf { it.isNotBlank() }
            ?: "Unknown Device"
        val upper = resolvedName.uppercase()
        val likelyNelko = upper.contains("P21") || upper.contains("NELKO") || upper.contains("NLK")
        return BluetoothPrinterDevice(
            name = resolvedName,
            address = device.address,
            isPaired = isPaired,
            isLikelyNelko = likelyNelko
        )
    }

    fun release() {
        stopScan()
        scope.launch { disconnectInternal() }
    }
}
