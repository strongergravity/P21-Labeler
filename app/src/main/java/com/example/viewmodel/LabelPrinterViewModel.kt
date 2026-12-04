package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.LabelRepository
import com.example.data.preferences.PrinterPreferencesRepository
import com.example.model.BluetoothPrinterDevice
import com.example.model.ClipArtPosition
import com.example.model.HorizontalTextAlign
import com.example.model.LabelDraft
import com.example.model.PrinterSettings
import com.example.model.PrinterState
import com.example.model.TransportType
import com.example.model.VerticalTextAlign
import com.example.printer.NelkoBluetoothManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LabelPrinterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getInstance(application)
    private val labelRepository = LabelRepository(database.labelDao())
    private val prefsRepository = PrinterPreferencesRepository(application)
    private val bluetoothManager = NelkoBluetoothManager(application)

    val printerState: StateFlow<PrinterState> = bluetoothManager.printerState
    val pairedDevices: StateFlow<List<BluetoothPrinterDevice>> = bluetoothManager.pairedDevices
    val discoveredDevices: StateFlow<List<BluetoothPrinterDevice>> = bluetoothManager.discoveredDevices

    val printerSettings: StateFlow<PrinterSettings> = prefsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = PrinterSettings()
    )

    val savedLabels: StateFlow<List<LabelDraft>> = labelRepository.savedLabels.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    private val _editorDraft = MutableStateFlow(LabelDraft())
    val editorDraft: StateFlow<LabelDraft> = _editorDraft.asStateFlow()

    private val _uiEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val uiEvents: SharedFlow<String> = _uiEvents.asSharedFlow()

    init {
        if (bluetoothManager.hasRequiredPermissions()) {
            bluetoothManager.refreshPairedDevices()
        }
    }

    fun requiredBluetoothPermissions(): Array<String> = bluetoothManager.requiredPermissions()

    fun hasBluetoothPermissions(): Boolean = bluetoothManager.hasRequiredPermissions()

    fun isBluetoothAvailable(): Boolean = bluetoothManager.isBluetoothAvailable()

    fun isBluetoothEnabled(): Boolean = bluetoothManager.isBluetoothEnabled()

    fun refreshPairedDevices() {
        bluetoothManager.refreshPairedDevices()
    }

    fun startDeviceScan() {
        bluetoothManager.refreshPairedDevices()
        bluetoothManager.startScan()
    }

    fun stopDeviceScan() {
        bluetoothManager.stopScan()
    }

    fun connectToDevice(device: BluetoothPrinterDevice) {
        viewModelScope.launch {
            val pref = printerSettings.value.transportPreference
            val ok = bluetoothManager.connect(device.address, device.name, pref)
            if (ok && printerSettings.value.preferredAddress == null) {
                prefsRepository.setPreferredPrinter(device.address, device.name)
            }
        }
    }

    fun connectToPreferredPrinter() {
        val settings = printerSettings.value
        val address = settings.preferredAddress
        if (address.isNullOrBlank()) {
            _uiEvents.tryEmit("Select a printer in Printer Connections first.")
            return
        }
        viewModelScope.launch {
            bluetoothManager.connect(address, settings.preferredName, settings.transportPreference)
        }
    }

    fun disconnectPrinter() {
        bluetoothManager.disconnect()
    }

    fun refreshBattery() {
        viewModelScope.launch {
            bluetoothManager.refreshBattery()
        }
    }

    fun setPreferredPrinter(device: BluetoothPrinterDevice) {
        viewModelScope.launch {
            prefsRepository.setPreferredPrinter(device.address, device.name)
            _uiEvents.tryEmit("Saved ${device.name} as default printer.")
        }
    }

    fun clearPreferredPrinter() {
        viewModelScope.launch {
            prefsRepository.setPreferredPrinter(null, null)
        }
    }

    fun updateDensity(density: Int) {
        viewModelScope.launch { prefsRepository.updateDensity(density) }
    }

    fun updateGapMm(gapMm: Int) {
        viewModelScope.launch { prefsRepository.updateGapMm(gapMm) }
    }

    fun updateFeedOffsetMm(offsetMm: Int) {
        viewModelScope.launch { prefsRepository.updateFeedOffsetMm(offsetMm) }
    }

    fun updateTransportPreference(transport: TransportType) {
        viewModelScope.launch { prefsRepository.updateTransportPreference(transport) }
    }

    fun alignAndFeedRoll() {
        viewModelScope.launch {
            val result = bluetoothManager.alignAndFeedRoll(printerSettings.value)
            result.onSuccess {
                _uiEvents.tryEmit("Label roll aligned and fed to next gap.")
            }.onFailure { err ->
                _uiEvents.tryEmit(err.message ?: "Connect printer before aligning roll.")
            }
        }
    }

    fun startNewLabel() {
        _editorDraft.value = LabelDraft(
            id = 0L,
            title = "",
            text = "",
            fontSizeSp = 20f,
            horizontalAlign = HorizontalTextAlign.CENTER,
            verticalAlign = VerticalTextAlign.CENTER,
            wordWrap = true
        )
    }

    fun openSavedLabel(id: Long) {
        viewModelScope.launch {
            val loaded = labelRepository.getLabel(id)
            if (loaded != null) {
                _editorDraft.value = loaded
            } else {
                _uiEvents.tryEmit("Label not found.")
            }
        }
    }

    fun openDraftInEditor(draft: LabelDraft) {
        _editorDraft.value = draft
    }

    fun updateTitle(title: String) {
        _editorDraft.update { it.copy(title = title) }
    }

    fun updateText(text: String) {
        _editorDraft.update { it.copy(text = text) }
    }

    fun updateFont(fontId: String) {
        _editorDraft.update { it.copy(fontId = fontId) }
    }

    fun updateFontSize(sizeSp: Float) {
        _editorDraft.update { it.copy(fontSizeSp = sizeSp.coerceIn(10f, 42f)) }
    }

    fun updateBold(isBold: Boolean) {
        _editorDraft.update { it.copy(isBold = isBold) }
    }

    fun updateItalic(isItalic: Boolean) {
        _editorDraft.update { it.copy(isItalic = isItalic) }
    }

    fun updateHorizontalAlign(align: HorizontalTextAlign) {
        _editorDraft.update { it.copy(horizontalAlign = align) }
    }

    fun updateVerticalAlign(align: VerticalTextAlign) {
        _editorDraft.update { it.copy(verticalAlign = align) }
    }

    fun updateWordWrap(enabled: Boolean) {
        _editorDraft.update { it.copy(wordWrap = enabled) }
    }

    fun updateClipArt(iconId: String?) {
        _editorDraft.update { it.copy(iconId = iconId) }
    }

    fun updateClipArtPosition(position: ClipArtPosition) {
        _editorDraft.update { it.copy(iconPosition = position) }
    }

    fun saveCurrentLabel(customTitle: String? = null) {
        viewModelScope.launch {
            val current = _editorDraft.value
            val updated = if (customTitle != null) current.copy(title = customTitle) else current
            val savedId = labelRepository.saveLabel(updated)
            val reloaded = labelRepository.getLabel(savedId)
            if (reloaded != null) {
                _editorDraft.value = reloaded
            }
            _uiEvents.tryEmit("Label saved.")
        }
    }

    fun duplicateSavedLabel(draft: LabelDraft) {
        viewModelScope.launch {
            labelRepository.duplicateLabel(draft)
            _uiEvents.tryEmit("Label duplicated.")
        }
    }

    fun deleteSavedLabel(id: Long) {
        viewModelScope.launch {
            labelRepository.deleteLabel(id)
            if (_editorDraft.value.id == id) {
                _editorDraft.update { it.copy(id = 0L) }
            }
            _uiEvents.tryEmit("Label deleted.")
        }
    }

    fun printCurrentLabel() {
        val current = _editorDraft.value
        if (current.text.isBlank() && current.iconId == null) {
            _uiEvents.tryEmit("Add text or clip art before printing.")
            return
        }
        viewModelScope.launch {
            val result = bluetoothManager.printLabel(current, printerSettings.value)
            result.onSuccess {
                _uiEvents.tryEmit("Label printed! Roll advanced for next label.")
            }.onFailure { err ->
                _uiEvents.tryEmit(err.message ?: "Failed to print label.")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        bluetoothManager.release()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LabelPrinterViewModel(application) as T
        }
    }
}
