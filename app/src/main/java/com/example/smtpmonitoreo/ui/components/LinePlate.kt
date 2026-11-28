package com.example.smtpmonitoreo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.SMTPmonitoreoTheme
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric

/**
 * Placa numerada de una línea, como la del parabrisas del minibús.
 * Solo presenta datos que ya existen: el número de línea y el color de su ruta.
 */
@Composable
fun LinePlate(
    line: String,
    modifier: Modifier = Modifier,
    color: Color = SignalPrimary,
    compact: Boolean = false
) {
    // El texto se adapta a la luminosidad del fondo para mantener el contraste
    val onColor = if (color.luminance() > 0.45f) DarkBackground else Color.White

    Box(
        modifier = modifier
            .defaultMinSize(
                minWidth = if (compact) 36.dp else 48.dp,
                minHeight = if (compact) 24.dp else 32.dp
            )
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .clearAndSetSemantics { contentDescription = "Línea $line" }
            .padding(horizontal = if (compact) 8.dp else 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = line,
            color = onColor,
            fontFamily = SmtpNumeric,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 14.sp else 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Convierte el colorHex de una ruta en Color; si no es válido, usa el color de respaldo. */
fun routeColor(hex: String, fallback: Color = SignalPrimary): Color =
    runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(fallback)

@Preview(showBackground = true, backgroundColor = 0xFF0C1116)
@Composable
private fun LinePlatePreview() {
    SMTPmonitoreoTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LinePlate("102", color = routeColor("#00F0FF"))
            LinePlate("231", color = routeColor("#00FF9D"))
            LinePlate("Trufi 45", color = routeColor("#B056FF"))
            LinePlate("305", color = routeColor("#FFB700"), compact = true)
            LinePlate("240", color = routeColor("#FF5C8A"), compact = true)
        }
    }
}