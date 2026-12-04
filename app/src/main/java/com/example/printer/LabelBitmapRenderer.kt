package com.example.printer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.VectorGroup
import androidx.compose.ui.graphics.vector.VectorNode
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.core.content.res.ResourcesCompat
import com.example.model.ClipArtCatalog
import com.example.model.ClipArtPosition
import com.example.model.HorizontalTextAlign
import com.example.model.LabelDraft
import com.example.model.VerticalTextAlign
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

/**
 * Renders a [LabelDraft] onto a 320 x 112 dot (40 x 14 mm @ 203 DPI) monochrome canvas,
 * rotates it 90 degrees for the 14 mm Nelko P21 printhead (112 x 320 dots),
 * and packs it into TSPL 1-bpp BITMAP bytes (0 = black/burn, 1 = white).
 */
object LabelBitmapRenderer {
    const val DESIGN_WIDTH_PX = NelkoP21Protocol.LABEL_LENGTH_DOTS   // 320 dots = 40mm
    const val DESIGN_HEIGHT_PX = NelkoP21Protocol.HEAD_WIDTH_DOTS    // 112 dots = 14mm
    private const val MARGIN_X = 12f
    private const val MARGIN_Y = 6f
    private const val ICON_GAP = 10f

    fun renderLandscapeBitmap(context: Context, draft: LabelDraft): Bitmap {
        val bitmap = Bitmap.createBitmap(DESIGN_WIDTH_PX, DESIGN_HEIGHT_PX, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val clipItem = ClipArtCatalog.findById(draft.iconId)
        val contentLeft = MARGIN_X
        val contentTop = MARGIN_Y
        val contentRight = DESIGN_WIDTH_PX - MARGIN_X
        val contentBottom = DESIGN_HEIGHT_PX - MARGIN_Y
        val contentWidth = contentRight - contentLeft
        val contentHeight = contentBottom - contentTop

        val hasText = draft.text.isNotBlank()
        val iconSize = if (clipItem != null) {
            val base = if (!hasText) {
                contentHeight * 0.85f
            } else {
                contentHeight * draft.iconSizeRatio.coerceIn(0.45f, 0.9f)
            }
            base.coerceAtLeast(24f)
        } else 0f

        var textLeft = contentLeft
        var textTop = contentTop
        var textWidth = contentWidth
        var textHeight = contentHeight

        // Compute icon bounds & remaining text area
        if (clipItem != null) {
            val iconRect = when {
                !hasText -> {
                    val x = when (draft.horizontalAlign) {
                        HorizontalTextAlign.LEFT -> contentLeft
                        HorizontalTextAlign.CENTER -> contentLeft + (contentWidth - iconSize) / 2f
                        HorizontalTextAlign.RIGHT -> contentRight - iconSize
                    }
                    val y = when (draft.verticalAlign) {
                        VerticalTextAlign.TOP -> contentTop
                        VerticalTextAlign.CENTER -> contentTop + (contentHeight - iconSize) / 2f
                        VerticalTextAlign.BOTTOM -> contentBottom - iconSize
                    }
                    RectF(x, y, x + iconSize, y + iconSize)
                }

                draft.iconPosition == ClipArtPosition.LEFT -> {
                    val y = contentTop + (contentHeight - iconSize) / 2f
                    textLeft = contentLeft + iconSize + ICON_GAP
                    textWidth = (contentRight - textLeft).coerceAtLeast(20f)
                    RectF(contentLeft, y, contentLeft + iconSize, y + iconSize)
                }

                else -> { // ClipArtPosition.RIGHT
                    val y = contentTop + (contentHeight - iconSize) / 2f
                    val x = contentRight - iconSize
                    textWidth = (x - ICON_GAP - contentLeft).coerceAtLeast(20f)
                    RectF(x, y, x + iconSize, y + iconSize)
                }
            }
            drawImageVector(canvas, clipItem.icon, iconRect)
        }

        if (hasText) {
            val baseTypeface = ResourcesCompat.getFont(context, draft.fontOption.fontRes)
            val typefaceStyle = when {
                draft.isBold && draft.isItalic -> Typeface.BOLD_ITALIC
                draft.isBold -> Typeface.BOLD
                draft.isItalic -> Typeface.ITALIC
                else -> Typeface.NORMAL
            }
            val styledTypeface = Typeface.create(baseTypeface, typefaceStyle)
            val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.BLACK
                textSize = draft.fontSizeSp * 2.2f
                typeface = styledTypeface
                isFakeBoldText = draft.isBold && !styledTypeface.isBold
                textSkewX = if (draft.isItalic && !styledTypeface.isItalic) -0.25f else 0f
            }

            val alignment = when (draft.horizontalAlign) {
                HorizontalTextAlign.LEFT -> Layout.Alignment.ALIGN_NORMAL
                HorizontalTextAlign.CENTER -> Layout.Alignment.ALIGN_CENTER
                HorizontalTextAlign.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
            }

            val availableWidthInt = textWidth.toInt().coerceAtLeast(1)
            val layoutWidthInt = if (draft.wordWrap) {
                availableWidthInt
            } else {
                val maxLinePx = draft.text.lines().maxOfOrNull { line ->
                    ceil(textPaint.measureText(line)).toInt()
                } ?: availableWidthInt
                max(availableWidthInt, maxLinePx)
            }

            val staticLayout = StaticLayout.Builder
                .obtain(draft.text, 0, draft.text.length, textPaint, layoutWidthInt)
                .setAlignment(alignment)
                .setIncludePad(false)
                .setLineSpacing(0f, 1.08f)
                .build()

            val drawnHeight = staticLayout.height.toFloat()
            val yOffset = when (draft.verticalAlign) {
                VerticalTextAlign.TOP -> textTop
                VerticalTextAlign.CENTER -> textTop + (textHeight - drawnHeight) / 2f
                VerticalTextAlign.BOTTOM -> textTop + (textHeight - drawnHeight)
            }

            val xOffset = if (draft.wordWrap) {
                textLeft
            } else {
                val overflow = (layoutWidthInt - availableWidthInt).toFloat()
                when (draft.horizontalAlign) {
                    HorizontalTextAlign.LEFT -> textLeft
                    HorizontalTextAlign.CENTER -> textLeft - overflow / 2f
                    HorizontalTextAlign.RIGHT -> textLeft - overflow
                }
            }

            canvas.save()
            canvas.clipRect(textLeft, textTop, textLeft + textWidth, textTop + textHeight)
            canvas.translate(xOffset, yOffset)
            staticLayout.draw(canvas)
            canvas.restore()
        }

        return bitmap
    }

    /**
     * Rotates the 320x112 landscape design bitmap 90 degrees clockwise to 112x320
     * and encodes it as packed 1-bpp TSPL bitmap bytes (0 = black dot, 1 = white dot).
     */
    fun encodeForNelkoP21(landscapeBitmap: Bitmap): ByteArray {
        val matrix = Matrix().apply { postRotate(90f) }
        val printBitmap = Bitmap.createBitmap(
            landscapeBitmap,
            0,
            0,
            landscapeBitmap.width,
            landscapeBitmap.height,
            matrix,
            false
        )

        val width = printBitmap.width   // 112
        val height = printBitmap.height // 320
        val widthBytes = (width + 7) / 8
        val pixels = IntArray(width * height)
        printBitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val output = ByteArray(widthBytes * height)
        for (y in 0 until height) {
            val rowOffset = y * width
            val outRowOffset = y * widthBytes
            for (byteCol in 0 until widthBytes) {
                var packed = 0xFF // default all white (1 = unburned)
                for (bit in 0 until 8) {
                    val x = byteCol * 8 + bit
                    if (x < width) {
                        val argb = pixels[rowOffset + x]
                        val r = Color.red(argb)
                        val g = Color.green(argb)
                        val b = Color.blue(argb)
                        val luma = (0.299 * r + 0.587 * g + 0.114 * b)
                        if (luma < 160.0) {
                            // Clear bit -> 0 means burn black dot in TSPL BITMAP
                            packed = packed and (1 shl (7 - bit)).inv()
                        }
                    }
                }
                output[outRowOffset + byteCol] = packed.toByte()
            }
        }
        printBitmap.recycle()
        return output
    }

    private fun drawImageVector(canvas: Canvas, imageVector: ImageVector, bounds: RectF) {
        val scaleX = bounds.width() / imageVector.viewportWidth
        val scaleY = bounds.height() / imageVector.viewportHeight
        val scale = min(scaleX, scaleY)
        val dx = bounds.left + (bounds.width() - imageVector.viewportWidth * scale) / 2f
        val dy = bounds.top + (bounds.height() - imageVector.viewportHeight * scale) / 2f

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.FILL
        }

        canvas.save()
        canvas.translate(dx, dy)
        canvas.scale(scale, scale)
        drawVectorNode(canvas, imageVector.root, paint)
        canvas.restore()
    }

    private fun drawVectorNode(canvas: Canvas, node: VectorNode, paint: Paint) {
        when (node) {
            is VectorGroup -> {
                canvas.save()
                canvas.translate(node.translationX, node.translationY)
                canvas.rotate(node.rotation, node.pivotX, node.pivotY)
                canvas.scale(node.scaleX, node.scaleY, node.pivotX, node.pivotY)
                for (i in 0 until node.size) {
                    drawVectorNode(canvas, node[i], paint)
                }
                canvas.restore()
            }

            is VectorPath -> {
                val composePath = node.pathData.toPath()
                val androidPath = Path(composePath.asAndroidPath())
                androidPath.fillType = if (node.pathFillType == androidx.compose.ui.graphics.PathFillType.EvenOdd) {
                    Path.FillType.EVEN_ODD
                } else {
                    Path.FillType.WINDING
                }
                canvas.drawPath(androidPath, paint)
            }
        }
    }
}
