package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.data.model.InfractionModel
import com.example.smtpmonitoreo.data.model.InfractionStatus
import com.example.smtpmonitoreo.domain.DateFormats
import com.example.smtpmonitoreo.domain.InfractionDraft
import com.example.smtpmonitoreo.domain.InfractionReasons
import com.example.smtpmonitoreo.ui.components.ActionButton
import com.example.smtpmonitoreo.ui.components.AppTextField
import com.example.smtpmonitoreo.ui.components.DropdownSelector
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.FormError
import com.example.smtpmonitoreo.ui.components.LinePlate
import com.example.smtpmonitoreo.ui.components.ListCard
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.components.StatusPill
import com.example.smtpmonitoreo.ui.components.routeColor
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.StatusWarn
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary

// ------------------------------------------------------------------
// TAB 4: FISCALIZACIÓN Y CONTROL DE INFRACCIONES (RF-44)
// ------------------------------------------------------------------
@Composable
internal fun FiscalizacionTab(
    state: AlcaldiaUiState,
    onDraftChanged: (InfractionDraft) -> Unit,
    onSave: () -> Unit,
    onMarkPaid: (InfractionModel) -> Unit
) {
    val d = state.infractionDraft

    SectionLabel("Emitir infracción vehicular")
    Spacer(modifier = Modifier.height(10.dp))

    FormCard {
        AppTextField(
            value = d.plate,
            onValueChange = { onDraftChanged(d.copy(plate = it.uppercase().take(10))) },
            label = "Placa del vehículo (ej: 4521-FGH)"
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "La línea se toma de la unidad registrada.",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(10.dp))
        Text("Motivo de la infracción", fontSize = 12.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        DropdownSelector(
            value = d.reason,
            options = InfractionReasons.all,
            onSelect = { onDraftChanged(d.copy(reason = it)) }
        )

        Spacer(modifier = Modifier.height(10.dp))
        AppTextField(
            value = d.amount,
            onValueChange = { onDraftChanged(d.copy(amount = it)) },
            label = "Monto de la multa (Bs)",
            keyboardType = KeyboardType.Decimal
        )

        FormError(state.infractionError)
        Spacer(modifier = Modifier.height(14.dp))
        ActionButton(
            text = "Emitir sanción municipal",
            color = SignalPrimary,
            contentColor = DarkBackground,
            onClick = onSave
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    SectionLabel("Infracciones registradas (${state.infractions.size})")
    Spacer(modifier = Modifier.height(10.dp))

    if (state.infractions.isEmpty()) {
        Text(text = "Aún no hay infracciones registradas.", fontSize = 13.sp, color = TextSecondary)
    }

    state.sortedInfractions.forEach { infraction ->
        // Color de la placa: el de la ruta oficial de esa línea (si existe)
        val lineColor = state.routes
            .firstOrNull { it.lineNumber == infraction.lineNumber }
            ?.colorHex
            ?.let { routeColor(it) }
            ?: SignalPrimary

        ListCard {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (infraction.lineNumber.isNotBlank()) {
                    LinePlate(line = infraction.lineNumber, color = lineColor, compact = true)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Placa ${infraction.vehiclePlate}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = infraction.reason,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = DateFormats.date(infraction.timestamp),
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Bs ${"%.2f".format(infraction.fineAmountBs)}",
                    fontFamily = SmtpNumeric,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                StatusPill(text = infraction.status.label, color = infractionColor(infraction.status))
                if (infraction.status == InfractionStatus.EMITIDA) {
                    TextButton(
                        onClick = { onMarkPaid(infraction) },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Marcar pagada", fontSize = 12.sp, color = StatusOk)
                    }
                }
            }
        }
    }
}

private fun infractionColor(status: InfractionStatus): Color = when (status) {
    InfractionStatus.EMITIDA -> StatusWarn
    InfractionStatus.PAGADA -> StatusOk
    InfractionStatus.APELADA -> SignalPrimary
}