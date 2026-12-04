package com.example.model

enum class ConnectionStatus {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    ERROR
}

enum class TransportType(val displayName: String) {
    AUTO("Auto (SPP -> BLE)"),
    SPP_CLASSIC("Bluetooth Classic (SPP)"),
    BLE_GATT("Bluetooth Low Energy (BLE)")
}

data class BluetoothPrinterDevice(
    val name: String,
    val address: String,
    val isPaired: Boolean,
    val isLikelyNelko: Boolean
)

data class PrinterState(
    val status: ConnectionStatus = ConnectionStatus.DISCONNECTED,
    val connectedDevice: BluetoothPrinterDevice? = null,
    val batteryPercent: Int? = null,
    val transportUsed: TransportType? = null,
    val statusMessage: String? = null,
    val isPrinting: Boolean = false,
    val isScanning: Boolean = false
)

data class PrinterSettings(
    val preferredAddress: String? = null,
    val preferredName: String? = null,
    val density: Int = 8,
    val gapMm: Int = 5,
    val feedOffsetMm: Int = 0,
    val transportPreference: TransportType = TransportType.AUTO
)
