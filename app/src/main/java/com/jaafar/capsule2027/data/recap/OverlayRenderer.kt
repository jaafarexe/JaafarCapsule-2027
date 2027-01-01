package com.jaafar.capsule2027.data.recap

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import com.jaafar.capsule2027.R
import com.jaafar.capsule2027.core.designsystem.theme.CapsuleColorTokens
import com.jaafar.capsule2027.domain.model.UnlockedCapsuleClip

/**
 * Renders an Arabic RTL Liquid Glass lower-third overlay at 1080×1920 for Media3 Transformer.
 * Eagerly recycles bitmap when released so 365 overlays never sit in RAM simultaneously.
 */
@UnstableApi
class LiquidGlassLowerThirdOverlay(
    context: Context,
    private val clip: UnlockedCapsuleClip,
    private val tokens: CapsuleColorTokens,
    private val includeDate: Boolean,
    private val includeMood: Boolean,
    private val includeNote: Boolean
) : BitmapOverlay() {

    private val appContext = context.applicationContext
    private var cachedBitmap: Bitmap? = null

    override fun getBitmap(presentationTimeUs: Long): Bitmap {
        cachedBitmap?.let { if (!it.isRecycled) return it }
        val bmp = renderBitmap()
        cachedBitmap = bmp
        return bmp
    }

    override fun release() {
        super.release()
        cachedBitmap?.let { if (!it.isRecycled) it.recycle() }
        cachedBitmap = null
    }

    private fun renderBitmap(): Bitmap {
        val width = 1080
        val height = 1920
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        if (!includeDate && !includeMood && !includeNote) return bitmap

        val regularTypeface = ResourcesCompat.getFont(appContext, R.font.ibm_plex_sans_arabic_regular) ?: Typeface.DEFAULT
        val boldTypeface = ResourcesCompat.getFont(appContext, R.font.ibm_plex_sans_arabic_bold) ?: Typeface.DEFAULT_BOLD

        val horizontalMargin = 64f
        val bottomMargin = 140f
        val pillWidth = width - horizontalMargin * 2f
        val innerPad = 36f

        val headerParts = buildList {
            if (includeDate) add(clip.dateKey.replace('-', '/'))
            if (includeMood) add("${clip.mood.emoji} ${clip.mood.arabicLabel}")
        }
        val headerText = headerParts.joinToString("  •  ")
        val noteText = if (includeNote && clip.note.isNotBlank()) clip.note else ""

        val headerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tokens.textPrimary.toArgb()
            textSize = 36f
            typeface = boldTypeface
            textAlign = Paint.Align.RIGHT
        }
        val tagPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tokens.primaryAccent.toArgb()
            textSize = 24f
            typeface = boldTypeface
            textAlign = Paint.Align.LEFT
        }
        val notePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tokens.textSecondary.toArgb()
            textSize = 31f
            typeface = regularTypeface
        }

        val noteLayout = if (noteText.isNotEmpty()) {
            StaticLayout.Builder.obtain(
                noteText,
                0,
                noteText.length,
                notePaint,
                (pillWidth - innerPad * 2).toInt()
            )
                .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                .setMaxLines(2)
                .setLineSpacing(6f, 1.0f)
                .build()
        } else {
            null
        }

        val pillHeight = innerPad * 2 + (if (headerText.isNotEmpty()) 48f else 0f) +
            (if (noteLayout != null) noteLayout.height + 16f else 0f)
        val top = height - bottomMargin - pillHeight
        val rect = RectF(horizontalMargin, top, width - horizontalMargin, height - bottomMargin)

        // Frosted lower-third fill
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tokens.glassTintFallback.copy(alpha = 0.88f).toArgb()
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, 38f, 38f, bgPaint)

        // Specular hairline rim
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = tokens.borderHighlight.copy(alpha = 0.65f).toArgb()
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawRoundRect(rect, 38f, 38f, borderPaint)

        // Micro brand watermark
        canvas.drawText("JaafarCapsule 2027", rect.left + innerPad, rect.top + innerPad + 28f, tagPaint)

        if (headerText.isNotEmpty()) {
            canvas.drawText(headerText, rect.right - innerPad, rect.top + innerPad + 34f, headerPaint)
        }

        if (noteLayout != null) {
            canvas.save()
            canvas.translate(rect.left + innerPad, rect.top + innerPad + 56f)
            noteLayout.draw(canvas)
            canvas.restore()
        }

        return bitmap
    }
}
