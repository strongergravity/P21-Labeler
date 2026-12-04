package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ClipArtCatalog
import com.example.model.ClipArtPosition
import com.example.model.HorizontalTextAlign
import com.example.model.LabelDraft
import com.example.model.VerticalTextAlign
import com.example.printer.LabelBitmapRenderer
import kotlin.math.max

/**
 * Tactile 40 mm x 14 mm thermal label preview pane.
 * Uses a 320 x 112 virtual coordinate scale matching [LabelBitmapRenderer].
 */
@Composable
fun LabelPreviewPane(
    draft: LabelDraft,
    modifier: Modifier = Modifier,
    showRuler: Boolean = true,
    emptyHint: String = "14 × 40 mm Label Preview"
) {
    val clipItem = ClipArtCatalog.findById(draft.iconId)
    val labelShape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showRuler) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "0 mm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "40 × 14 mm • 203 DPI",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "40 mm",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(40f / 14f)
                .shadow(elevation = if (showRuler) 6.dp else 2.dp, shape = labelShape)
                .clip(labelShape)
                .background(Color.White)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                    shape = labelShape
                )
        ) {
            val scale = maxWidth.value / LabelBitmapRenderer.DESIGN_WIDTH_PX.toFloat()
            val padX = (12f * scale).dp
            val padY = (6f * scale).dp
            val iconGap = (10f * scale).dp

            // Subtle printable margin guide + side perforation notches
            val guideColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
            val notchColor = MaterialTheme.colorScheme.surfaceVariant
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (showRuler) {
                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    drawRect(
                        color = guideColor,
                        topLeft = Offset(padX.toPx(), padY.toPx()),
                        size = androidx.compose.ui.geometry.Size(
                            width = (size.width - padX.toPx() * 2f).coerceAtLeast(0f),
                            height = (size.height - padY.toPx() * 2f).coerceAtLeast(0f)
                        ),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = dash
                        )
                    )
                }
                // Left & right roll gap notches
                val notchR = 4.dp.toPx()
                drawCircle(color = notchColor, radius = notchR, center = Offset(0f, size.height / 2f))
                drawCircle(color = notchColor, radius = notchR, center = Offset(size.width, size.height / 2f))
            }

            val hasText = draft.text.isNotBlank()
            val contentHeightVirtual = LabelBitmapRenderer.DESIGN_HEIGHT_PX - 12f
            val iconSizeVirtual = if (clipItem != null) {
                val base = if (!hasText) {
                    contentHeightVirtual * 0.85f
                } else {
                    contentHeightVirtual * draft.iconSizeRatio.coerceIn(0.45f, 0.9f)
                }
                max(24f, base)
            } else 0f
            val iconSizeDp = (iconSizeVirtual * scale).dp

            val textAlign = when (draft.horizontalAlign) {
                HorizontalTextAlign.LEFT -> TextAlign.Start
                HorizontalTextAlign.CENTER -> TextAlign.Center
                HorizontalTextAlign.RIGHT -> TextAlign.End
            }

            val boxAlignment = when (draft.verticalAlign to draft.horizontalAlign) {
                VerticalTextAlign.TOP to HorizontalTextAlign.LEFT -> Alignment.TopStart
                VerticalTextAlign.TOP to HorizontalTextAlign.CENTER -> Alignment.TopCenter
                VerticalTextAlign.TOP to HorizontalTextAlign.RIGHT -> Alignment.TopEnd
                VerticalTextAlign.CENTER to HorizontalTextAlign.LEFT -> Alignment.CenterStart
                VerticalTextAlign.CENTER to HorizontalTextAlign.CENTER -> Alignment.Center
                VerticalTextAlign.CENTER to HorizontalTextAlign.RIGHT -> Alignment.CenterEnd
                VerticalTextAlign.BOTTOM to HorizontalTextAlign.LEFT -> Alignment.BottomStart
                VerticalTextAlign.BOTTOM to HorizontalTextAlign.CENTER -> Alignment.BottomCenter
                else -> Alignment.BottomEnd
            }

            val fontSizeSp = (draft.fontSizeSp * 2.2f * scale).coerceAtLeast(6f).sp
            val lineHeightSp = (draft.fontSizeSp * 2.2f * 1.08f * scale).coerceAtLeast(7f).sp
            val labelTextStyle = TextStyle(
                fontFamily = draft.fontOption.toFontFamily(),
                fontSize = fontSizeSp,
                lineHeight = lineHeightSp,
                fontWeight = if (draft.isBold) FontWeight.Bold else FontWeight.Normal,
                fontStyle = if (draft.isItalic) FontStyle.Italic else FontStyle.Normal,
                fontSynthesis = FontSynthesis.All,
                color = Color.Black,
                textAlign = textAlign
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = padX, vertical = padY)
                    .clipToBounds()
            ) {
                if (!hasText && clipItem == null) {
                    Text(
                        text = emptyHint,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.Black.copy(alpha = 0.25f),
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else if (!hasText && clipItem != null) {
                    Icon(
                        imageVector = clipItem.icon,
                        contentDescription = clipItem.name,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(iconSizeDp)
                            .align(boxAlignment)
                    )
                } else if (clipItem != null) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (draft.iconPosition == ClipArtPosition.LEFT) {
                            Icon(
                                imageVector = clipItem.icon,
                                contentDescription = clipItem.name,
                                tint = Color.Black,
                                modifier = Modifier.size(iconSizeDp)
                            )
                            Spacer(modifier = Modifier.width(iconGap))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clipToBounds(),
                            contentAlignment = boxAlignment
                        ) {
                            LabelTextContent(
                                text = draft.text,
                                wordWrap = draft.wordWrap,
                                style = labelTextStyle,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (draft.iconPosition == ClipArtPosition.RIGHT) {
                            Spacer(modifier = Modifier.width(iconGap))
                            Icon(
                                imageVector = clipItem.icon,
                                contentDescription = clipItem.name,
                                tint = Color.Black,
                                modifier = Modifier.size(iconSizeDp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clipToBounds(),
                        contentAlignment = boxAlignment
                    ) {
                        LabelTextContent(
                            text = draft.text,
                            wordWrap = draft.wordWrap,
                            style = labelTextStyle,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabelTextContent(
    text: String,
    wordWrap: Boolean,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = style,
        softWrap = wordWrap,
        overflow = TextOverflow.Clip,
        modifier = modifier
    )
}
