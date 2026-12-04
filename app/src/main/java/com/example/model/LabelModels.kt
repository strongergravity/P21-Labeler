package com.example.model

import androidx.annotation.FontRes
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R

enum class HorizontalTextAlign {
    LEFT,
    CENTER,
    RIGHT
}

enum class VerticalTextAlign {
    TOP,
    CENTER,
    BOTTOM
}

enum class ClipArtPosition(val displayName: String) {
    LEFT("Left"),
    RIGHT("Right")
}

enum class LabelFontOption(
    val id: String,
    val displayName: String,
    @FontRes val fontRes: Int
) {
    PLUS_JAKARTA_SANS("plus_jakarta_sans", "Jakarta Sans", R.font.plus_jakarta_sans),
    ROBOTO("roboto", "Roboto", R.font.roboto),
    SPACE_GROTESK("space_grotesk", "Space Grotesk", R.font.space_grotesk),
    JETBRAINS_MONO("jetbrains_mono", "JetBrains Mono", R.font.jetbrains_mono),
    OSWALD("oswald", "Oswald", R.font.oswald),
    PLAYFAIR_DISPLAY("playfair_display", "Playfair", R.font.playfair_display),
    PACIFICO("pacifico", "Pacifico", R.font.pacifico);

    fun toFontFamily(): FontFamily = FontFamily(Font(fontRes))

    companion object {
        fun fromId(id: String): LabelFontOption =
            entries.firstOrNull { it.id == id } ?: PLUS_JAKARTA_SANS
    }
}

data class LabelDraft(
    val id: Long = 0L,
    val title: String = "",
    val text: String = "",
    val fontId: String = LabelFontOption.PLUS_JAKARTA_SANS.id,
    val fontSizeSp: Float = 20f,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val horizontalAlign: HorizontalTextAlign = HorizontalTextAlign.CENTER,
    val verticalAlign: VerticalTextAlign = VerticalTextAlign.CENTER,
    val wordWrap: Boolean = true,
    val iconId: String? = null,
    val iconPosition: ClipArtPosition = ClipArtPosition.LEFT,
    val iconSizeRatio: Float = 0.68f,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val fontOption: LabelFontOption
        get() = LabelFontOption.fromId(fontId)
}
