package com.example

import com.example.printer.NelkoP21Protocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NelkoP21ProtocolTest {

    @Test
    fun parseBatteryResponse_handlesAsciiAndBinaryFormats() {
        assertEquals(85, NelkoP21Protocol.parseBatteryResponse("BATTERY 85\r\n".toByteArray()))
        assertEquals(100, NelkoP21Protocol.parseBatteryResponse("BATTERY:100%\r\n".toByteArray()))

        val binaryFrame = "BATTERY".toByteArray(Charsets.US_ASCII) + byteArrayOf(72.toByte(), 0.toByte(), '\r'.code.toByte(), '\n'.code.toByte())
        assertEquals(72, NelkoP21Protocol.parseBatteryResponse(binaryFrame))

        assertNull(NelkoP21Protocol.parseBatteryResponse("STATUS OK\r\n".toByteArray()))
    }

    @Test
    fun buildPrintBitmapCommand_containsSizeGapBitmapAndPrintAdvance() {
        val dummyBitmap = ByteArray(14 * 320) { 0xFF.toByte() }
        val payload = NelkoP21Protocol.buildPrintBitmapCommand(
            bitmapBytes = dummyBitmap,
            widthBytes = 14,
            heightDots = 320,
            density = 9,
            gapMm = 5,
            feedOffsetMm = 0
        )
        val text = payload.toString(Charsets.US_ASCII)
        assertTrue(text.contains("SIZE 14 mm,40 mm\r\n"))
        assertTrue(text.contains("GAP 5 mm,0 mm\r\n"))
        assertTrue(text.contains("DENSITY 9\r\n"))
        assertTrue(text.contains("BITMAP 0,0,14,320,0,"))
        assertTrue(text.endsWith("\r\nPRINT 1,1\r\n"))
    }
}
