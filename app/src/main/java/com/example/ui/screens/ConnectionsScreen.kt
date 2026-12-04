package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerticalAlignBottom
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BluetoothPrinterDevice
import com.example.model.ConnectionStatus
import com.example.model.PrinterSettings
import com.example.model.PrinterState
import com.example.model.TransportType
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectionsScreen(
    hasBluetoothPermissions: Boolean,
    isBluetoothEnabled: Boolean,
    printerState: PrinterState,
    printerSettings: PrinterSettings,
    pairedDevices: List<BluetoothPrinterDevice>,
    discoveredDevices: List<BluetoothPrinterDevice>,
    onRequestPermissions: () -> Unit,
    onRequestEnableBluetooth: () -> Unit,
    onRefreshPaired: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onConnectDevice: (BluetoothPrinterDevice) -> Unit,
    onDisconnect: () -> Unit,
    onSetDefaultDevice: (BluetoothPrinterDevice) -> Unit,
    onAlignAndFeedRoll: () -> Unit,
    onUpdateDensity: (Int) -> Unit,
    onUpdateGapMm: (Int) -> Unit,
    onUpdateTransport: (TransportType) -> Unit,
    onNavigateBack: () -> Unit
) {
    LaunchedEffect(hasBluetoothPermissions) {
        if (hasBluetoothPermissions) {
            onRefreshPaired()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.connections_title)) },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("connections_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.nav_back)
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onRefreshPaired,
                        modifier = Modifier.testTag("refresh_paired_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh paired devices"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                // Permission & Adapter Status Banners
                if (!hasBluetoothPermissions) {
                    item {
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Bluetooth Access Required",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Grant Bluetooth permission to list paired devices, scan for nearby Nelko P21 printers, and print labels.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = onRequestPermissions,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("grant_bluetooth_permission_button")
                                ) {
                                    Text(stringResource(R.string.grant_bt_permission))
                                }
                            }
                        }
                    }
                } else if (!isBluetoothEnabled) {
                    item {
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Bluetooth is Turned Off",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Enable Bluetooth to connect to your Nelko P21 printer.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Button(
                                    onClick = onRequestEnableBluetooth,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("enable_bluetooth_button")
                                ) {
                                    Text("Turn On Bluetooth")
                                }
                            }
                        }
                    }
                }

                // Scan + Align Action Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { if (printerState.isScanning) onStopScan() else onStartScan() },
                            enabled = hasBluetoothPermissions && isBluetoothEnabled,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scan_devices_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (printerState.isScanning) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.stop_scan))
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.BluetoothSearching,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.scan_devices))
                            }
                        }

                        OutlinedButton(
                            onClick = onAlignAndFeedRoll,
                            enabled = printerState.status == ConnectionStatus.CONNECTED,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("align_feed_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerticalAlignBottom,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.align_feed_label))
                        }
                    }
                }

                // Paired Devices Section
                item {
                    Text(
                        text = stringResource(R.string.paired_devices),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (pairedDevices.isEmpty()) {
                    item {
                        EmptyDevicesPlaceholder(
                            message = if (hasBluetoothPermissions) {
                                "No paired Bluetooth devices found. Pair your Nelko P21 in Android Bluetooth settings or tap Scan Nearby."
                            } else {
                                "Grant Bluetooth permission to view paired devices."
                            }
                        )
                    }
                } else {
                    items(pairedDevices, key = { "paired_${it.address}" }) { device ->
                        PrinterDeviceRow(
                            device = device,
                            isConnected = printerState.status == ConnectionStatus.CONNECTED &&
                                printerState.connectedDevice?.address == device.address,
                            isConnecting = printerState.status == ConnectionStatus.CONNECTING &&
                                printerState.connectedDevice?.address == device.address,
                            isDefault = printerSettings.preferredAddress == device.address,
                            onConnect = { onConnectDevice(device) },
                            onDisconnect = onDisconnect,
                            onSetDefault = { onSetDefaultDevice(device) }
                        )
                    }
                }

                // Discovered Nearby Devices Section
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.discovered_devices),
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                if (discoveredDevices.isEmpty()) {
                    item {
                        EmptyDevicesPlaceholder(
                            message = if (printerState.isScanning) {
                                "Listening for nearby Bluetooth printers…"
                            } else {
                                "Tap Scan Nearby to search for nearby Nelko P21 printers."
                            }
                        )
                    }
                } else {
                    items(discoveredDevices, key = { "disc_${it.address}" }) { device ->
                        PrinterDeviceRow(
                            device = device,
                            isConnected = printerState.status == ConnectionStatus.CONNECTED &&
                                printerState.connectedDevice?.address == device.address,
                            isConnecting = printerState.status == ConnectionStatus.CONNECTING &&
                                printerState.connectedDevice?.address == device.address,
                            isDefault = printerSettings.preferredAddress == device.address,
                            onConnect = { onConnectDevice(device) },
                            onDisconnect = onDisconnect,
                            onSetDefault = { onSetDefaultDevice(device) }
                        )
                    }
                }

                // Printer Roll & Transport Settings Card
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    RollCalibrationCard(
                        settings = printerSettings,
                        onUpdateDensity = onUpdateDensity,
                        onUpdateGapMm = onUpdateGapMm,
                        onUpdateTransport = onUpdateTransport
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun PrinterDeviceRow(
    device: BluetoothPrinterDevice,
    isConnected: Boolean,
    isConnecting: Boolean,
    isDefault: Boolean,
    onConnect: () -> Unit,
    onDisconnect: () -> Unit,
    onSetDefault: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("device_row_${device.address}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (device.isLikelyNelko) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (device.isLikelyNelko) Icons.Filled.Print else Icons.Filled.Bluetooth,
                        contentDescription = null,
                        tint = if (device.isLikelyNelko) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = device.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (isDefault) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.preferred_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = device.address,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onSetDefault,
                    modifier = Modifier.testTag("set_default_${device.address}")
                ) {
                    Icon(
                        imageVector = if (isDefault) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = stringResource(R.string.set_as_default),
                        tint = if (isDefault) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                if (isConnected) {
                    OutlinedButton(
                        onClick = onDisconnect,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Connected")
                    }
                } else {
                    Button(
                        onClick = onConnect,
                        enabled = !isConnecting,
                        modifier = Modifier.height(40.dp)
                    ) {
                        Text(if (isConnecting) "…" else stringResource(R.string.btn_connect))
                    }
                }
            }
        }
    }
}

@Composable
private fun RollCalibrationCard(
    settings: PrinterSettings,
    onUpdateDensity: (Int) -> Unit,
    onUpdateGapMm: (Int) -> Unit,
    onUpdateTransport: (TransportType) -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "14×40mm Roll & Connection Settings",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Print Darkness (Density)", style = MaterialTheme.typography.bodyMedium)
                    Text("${settings.density} / 15", style = MaterialTheme.typography.labelMedium)
                }
                Slider(
                    value = settings.density.toFloat(),
                    onValueChange = { onUpdateDensity(it.roundToInt()) },
                    valueRange = 1f..15f,
                    steps = 13
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Label Gap Pitch", style = MaterialTheme.typography.bodyMedium)
                    Text("${settings.gapMm} mm", style = MaterialTheme.typography.labelMedium)
                }
                Slider(
                    value = settings.gapMm.toFloat(),
                    onValueChange = { onUpdateGapMm(it.roundToInt()) },
                    valueRange = 2f..8f,
                    steps = 5
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Bluetooth Transport", style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TransportType.entries.forEach { transport ->
                        val shortLabel = when (transport) {
                            TransportType.AUTO -> "Auto"
                            TransportType.SPP_CLASSIC -> "SPP"
                            TransportType.BLE_GATT -> "BLE"
                        }
                        FilterChip(
                            selected = settings.transportPreference == transport,
                            onClick = { onUpdateTransport(transport) },
                            label = { Text(shortLabel) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyDevicesPlaceholder(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(16.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
