package com.example.smtpmonitoreo.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.smtpmonitoreo.R
import com.example.smtpmonitoreo.ui.theme.DarkBackground

/** Texto corto para el marcador: "102" → "102", "Trufi 45" → "45". */
internal fun lineLabel(line: String): String =
    line.filter { it.isDigit() }.ifEmpty { line.take(3) }.take(4).ifBlank { "•" }

internal object MarkerIcons {
    private val cache = HashMap<String, BitmapDrawable>()

    fun get(context: Context, label: String, color: Int, selected: Boolean): BitmapDrawable {
        val key = "$label|$color|$selected"
        return cache.getOrPut(key) { draw(context.applicationContext, label, color, selected) }
    }

    private fun draw(context: Context, label: String, color: Int, selected: Boolean): BitmapDrawable {
        val density = context.resources.displayMetrics.density
        val size = ((if (selected) 56 else 40) * density).toInt()
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val c = size / 2f
        val dark = DarkBackground.toArgb()

        // Halo suave (más marcado si está seleccionada)
        paint.color = color
        paint.alpha = if (selected) 90 else 60
        canvas.drawCircle(c, c, c, paint)

        // Contorno oscuro: separa el marcador de las calles del mapa
        paint.alpha = 255
        paint.color = dark
        canvas.drawCircle(c, c, c * 0.80f, paint)

        // Anillo del color de la línea
        paint.color = color
        canvas.drawCircle(c, c, c * 0.74f, paint)

        // Centro oscuro
        paint.color = dark
        canvas.drawCircle(c, c, c * 0.58f, paint)

        // Aro blanco si está seleccionada
        if (selected) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2.5f * density
            paint.color = Color.WHITE
            canvas.drawCircle(c, c, c * 0.90f, paint)
            paint.style = Paint.Style.FILL
        }

        // Número de línea en Barlow Condensed (cae a la fuente del sistema si no carga)
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = ResourcesCompat.getFont(context, R.font.barlow_condensed_bold)
            ?: Typeface.DEFAULT_BOLD
        paint.textSize = size * if (label.length > 3) 0.32f else 0.40f
        val textY = c - (paint.descent() + paint.ascent()) / 2
        canvas.drawText(label, c, textY, paint)

        return BitmapDrawable(context.resources, bitmap)
    }
}