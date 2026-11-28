package com.example.smtpmonitoreo.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric

/** Marca de la app: la placa "SMTP". Es decorativa; el nombre ya aparece como texto al lado. */
@Composable
fun BrandPlate(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.clearAndSetSemantics { },
        shape = RoundedCornerShape(14.dp),
        color = SignalPrimary
    ) {
        Text(
            text = "SMTP",
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
            color = DarkBackground,
            fontFamily = SmtpNumeric,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            letterSpacing = 1.sp
        )
    }
}