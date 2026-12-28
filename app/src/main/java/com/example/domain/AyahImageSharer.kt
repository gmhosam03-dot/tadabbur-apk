package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

object AyahImageSharer {
    fun shareAyahAsImage(
        context: Context,
        surahName: String,
        ayahNumber: Int,
        ayahText: String
    ) {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep emerald gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(
                    Color.parseColor("#0B3D2E"),
                    Color.parseColor("#114E3B"),
                    Color.parseColor("#071F18")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Subtle gold ornamental double border
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C9A227")
            style = Paint.Style.STROKE
            strokeWidth = 5f
        }
        canvas.drawRoundRect(RectF(48f, 48f, width - 48f, height - 48f), 44f, 44f, borderPaint)

        borderPaint.strokeWidth = 2f
        borderPaint.alpha = 140
        canvas.drawRoundRect(RectF(68f, 68f, width - 68f, height - 68f), 34f, 34f, borderPaint)

        val amiri = ResourcesCompat.getFont(context, R.font.amiri)
        val cairo = ResourcesCompat.getFont(context, R.font.cairo)

        // Top app branding badge
        val brandPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E3C159")
            textSize = 52f
            typeface = amiri
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تدبر", width / 2f, 165f, brandPaint)

        // Surah subtitle pill
        val metaPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8D69B")
            textSize = 36f
            typeface = cairo
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            "$surahName • آية ${ArabicNormalizer.toArabicDigits(ayahNumber)}",
            width / 2f,
            245f,
            metaPaint
        )

        // Decorative divider line
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C9A227")
            strokeWidth = 2.5f
            alpha = 180
        }
        canvas.drawLine(240f, 290f, width - 240f, 290f, divPaint)

        // Ayah text centered with automatic scaling for long ayahs
        val fontSize = when {
            ayahText.length > 420 -> 40f
            ayahText.length > 260 -> 48f
            ayahText.length > 140 -> 56f
            else -> 66f
        }
        val ayahPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FDF8EC")
            textSize = fontSize
            typeface = amiri
        }
        val textWidth = width - 220
        val layout = StaticLayout.Builder.obtain(
            "﴿ $ayahText ﴾",
            0,
            ayahText.length + 4,
            ayahPaint,
            textWidth
        )
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(22f, 1.3f)
            .build()

        val textY = ((height - layout.height) / 2f).coerceAtLeast(330f)
        canvas.save()
        canvas.translate(110f, textY)
        layout.draw(canvas)
        canvas.restore()

        // Footer watermark
        canvas.drawLine(320f, height - 170f, width - 320f, height - 170f, divPaint)
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B5C7BE")
            textSize = 30f
            typeface = cairo
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("تطبيق تدبر • القرآن الكريم", width / 2f, height - 115f, footerPaint)

        // Save PNG to cache/shared/ and launch Android share sheet
        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val file = File(dir, "tadabbor_ayah_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, "$ayahText\n— $surahName (آية ${ArabicNormalizer.toArabicDigits(ayahNumber)})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "مشاركة الآية كصورة"))
    }
}
