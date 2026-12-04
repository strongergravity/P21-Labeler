package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.model.ClipArtPosition
import com.example.model.HorizontalTextAlign
import com.example.model.LabelDraft
import com.example.model.VerticalTextAlign

@Entity(tableName = "labels")
data class LabelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val text: String,
    val fontId: String,
    val fontSizeSp: Float,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val horizontalAlign: String,
    val verticalAlign: String,
    val wordWrap: Boolean,
    val iconId: String?,
    val iconPosition: String,
    val iconSizeRatio: Float,
    val updatedAt: Long
) {
    fun toDraft(): LabelDraft = LabelDraft(
        id = id,
        title = title,
        text = text,
        fontId = fontId,
        fontSizeSp = fontSizeSp,
        isBold = isBold,
        isItalic = isItalic,
        horizontalAlign = runCatching { HorizontalTextAlign.valueOf(horizontalAlign) }
            .getOrDefault(HorizontalTextAlign.CENTER),
        verticalAlign = runCatching { VerticalTextAlign.valueOf(verticalAlign) }
            .getOrDefault(VerticalTextAlign.CENTER),
        wordWrap = wordWrap,
        iconId = iconId,
        iconPosition = runCatching { ClipArtPosition.valueOf(iconPosition) }
            .getOrDefault(ClipArtPosition.LEFT),
        iconSizeRatio = iconSizeRatio,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDraft(draft: LabelDraft): LabelEntity {
            val resolvedTitle = draft.title.trim().ifEmpty {
                draft.text.trim().lineSequence().firstOrNull()?.take(28)?.ifEmpty { "Untitled Label" }
                    ?: "Untitled Label"
            }
            return LabelEntity(
                id = draft.id,
                title = resolvedTitle,
                text = draft.text,
                fontId = draft.fontId,
                fontSizeSp = draft.fontSizeSp,
                isBold = draft.isBold,
                isItalic = draft.isItalic,
                horizontalAlign = draft.horizontalAlign.name,
                verticalAlign = draft.verticalAlign.name,
                wordWrap = draft.wordWrap,
                iconId = draft.iconId,
                iconPosition = draft.iconPosition.name,
                iconSizeRatio = draft.iconSizeRatio,
                updatedAt = System.currentTimeMillis()
            )
        }
    }
}
