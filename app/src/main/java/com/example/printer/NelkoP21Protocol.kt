package com.example.printer

import java.io.ByteArrayOutputStream
import java.util.UUID

/**
 * Protocol helper for the Nelko P21 Bluetooth thermal label printer (14 x 40 mm @ 203 DPI).
 *
 * The P21 accepts line-based TSPL-style ASCII commands terminated by CRLF (`\r\n`)
 * over Bluetooth Classic (SPP/RFCOMM) or BLE GATT (service 0xFF00, write 0xFF02, notify 0xFF01).
 */
object NelkoP21Protocol {
    val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb")
    val BLE_SERVICE_UUID: UUID = UUID.fromString("0000ff00-0000-1000-8000-00805f9b34fb")
    val BLE_NOTIFY_UUID: UUID = UUID.fromString("0000ff01-0000-1000-8000-00805f9b34fb")
    val BLE_WRITE_UUID: UUID = UUID.fromString("0000ff02-0000-1000-8000-00805f9b34fb")
    val BLE_FLOW_UUID: UUID = UUID.fromString("0000ff03-0000-1000-8000-00805f9b34fb")
    val CCCD_UUID: UUID = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    // 14mm x 40mm at 203 DPI (~8 dots/mm)
    const val HEAD_WIDTH_DOTS = 112       // 14 mm * 8 dots/mm
    const val HEAD_WIDTH_BYTES = 14       // 112 / 8 bytes per scanline
    const val LABEL_LENGTH_DOTS = 320     // 40 mm * 8 dots/mm

    fun buildBatteryQuery(): ByteArray =
        "BATTERY?\r\n".toByteArray(Charsets.US_ASCII)

    fun buildStatusQuery(): ByteArray =
        "STATUS?\r\n".toByteArray(Charsets.US_ASCII)

    fun buildAlignAndFeedCommand(gapMm: Int = 5, feedOffsetMm: Int = 0): ByteArray {
        val cmd = buildString {
            append("SIZE 14 mm,40 mm\r\n")
            append("GAP $gapMm mm,$feedOffsetMm mm\r\n")
            append("HOME\r\n")
            append("FORMFEED\r\n")
        }
        return cmd.toByteArray(Charsets.US_ASCII)
    }

    /**
     * Builds the full TSPL print command sequence including raw 1-bpp bitmap bytes.
     * `PRINT 1,1` prints 1 copy and advances the roll past the gap so it is ready for the next label.
     */
    fun buildPrintBitmapCommand(
        bitmapBytes: ByteArray,
        widthBytes: Int = HEAD_WIDTH_BYTES,
        heightDots: Int = LABEL_LENGTH_DOTS,
        density: Int = 8,
        gapMm: Int = 5,
        feedOffsetMm: Int = 0
    ): ByteArray {
        val header = buildString {
            append("SIZE 14 mm,40 mm\r\n")
            append("GAP $gapMm mm,$feedOffsetMm mm\r\n")
            append("DIRECTION 1\r\n")
            append("REFERENCE 0,0\r\n")
            append("DENSITY ${density.coerceIn(1, 15)}\r\n")
            append("CLS\r\n")
            append("BITMAP 0,0,$widthBytes,$heightDots,0,")
        }.toByteArray(Charsets.US_ASCII)

        val footer = "\r\nPRINT 1,1\r\n".toByteArray(Charsets.US_ASCII)

        return ByteArrayOutputStream(header.size + bitmapBytes.size + footer.size).apply {
            write(header)
            write(bitmapBytes)
            write(footer)
        }.toByteArray()
    }

    /**
     * Parses battery response frames such as `BATTERY<b0><b1>\r\n` or ASCII `BATTERY 85\r\n`.
     */
    fun parseBatteryResponse(raw: ByteArray): Int? {
        if (raw.isEmpty()) return null
        val text = raw.toString(Charsets.US_ASCII)
        val marker = "BATTERY"
        val idx = text.indexOf(marker, ignoreCase = true)
        if (idx < 0) return null

        val afterIdx = idx + marker.length
        if (afterIdx >= raw.size) return null

        // Check if ASCII digits are present (e.g., "BATTERY 85" or "BATTERY:90%")
        val asciiTail = text.substring(afterIdx).trim { it == ' ' || it == ':' || it == '\r' || it == '\n' }
        val digitMatch = Regex("""\d{1,3}""").find(asciiTail)
        if (digitMatch != null) {
            val value = digitMatch.value.toIntOrNull()
            if (value != null && value in 0..100) return value
        }

        // Otherwise interpret 2-byte binary payload following "BATTERY"
        val payload = raw.copyOfRange(afterIdx, raw.size)
            .filter { it != '\r'.code.toByte() && it != '\n'.code.toByte() }
        if (payload.isEmpty()) return null

        val b0 = payload[0].toInt() and 0xFF
        val b1 = if (payload.size > 1) payload[1].toInt() and 0xFF else 0

        return when {
            b0 in 1..100 && (b1 == 0 || b1 == 1 || b1 == 0xFF) -> b0
            b1 in 1..100 -> b1
            b0 in 0..100 -> b0
            else -> null
        }
    }
}
