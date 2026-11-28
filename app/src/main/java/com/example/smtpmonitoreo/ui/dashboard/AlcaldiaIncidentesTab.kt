package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.data.model.IncidentReport
import com.example.smtpmonitoreo.data.model.IncidentStatus
import com.example.smtpmonitoreo.domain.DateFormats
import com.example.smtpmonitoreo.ui.components.ActionButton
import com.example.smtpmonitoreo.ui.components.AppTextField
import com.example.smtpmonitoreo.ui.components.FilterPill
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.LinePlate
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.components.StatusPill
import com.example.smtpmonitoreo.ui.components.routeColor
import com.example.smtpmonitoreo.ui.theme.BorderSubtle
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurfaceElevated
import com.example.smtpmonitoreo.ui.theme.DarkSurfaceVariant
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.StatusWarn
import com.example.smtpmonitoreo.ui.theme.TextMuted
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary

// ------------------------------------------------------------------
// TAB 3: RESOLUCIÓN DE INCIDENTES (RF-43)
// ------------------------------------------------------------------
@Composable
internal fun IncidentesTab(
    state: AlcaldiaUiState,
    onFilterSelected: (IncidentStatus?) -> Unit,
    onStartReview: (IncidentReport) -> Unit,
    onAskToResolve: (IncidentReport) -> Unit,
    onNoteChanged: (String) -> Unit,
    onConfirmResolve: () -> Unit,
    onDismissResolve: () -> Unit
) {
    SectionLabel("Reportes ciudadanos (${state.visibleIncidents.size})")
    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterPill(
            label = "Todos",
            selected = state.incidentFilter == null,
            color = SignalPrimary,
            modifier = Modifier.weight(1f),
            onClick = { onFilterSelected(null) }
        )
        IncidentStatus.entries.forEach { status ->
            FilterPill(
                label = status.label,
                selected = state.incidentFilter == status,
                color = incidentColor(status),
                modifier = Modifier.weight(1f),
                onClick = { onFilterSelected(status) }
            )
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    if (state.visibleIncidents.isEmpty()) {
        Text(
            text = "No hay reportes con este filtro.",
            fontSize = 13.sp,
            color = TextSecondary
        )
    }

    state.visibleIncidents.forEach { incident ->
        // Color de la placa: el de la ruta oficial de esa línea (si existe)
        val lineColor = state.routes
            .firstOrNull { it.lineNumber == incident.lineNumber }
            ?.colorHex
            ?.let { routeColor(it) }
            ?: SignalPrimary

        IncidentCard(
            incident = incident,
            onStartReview = { onStartReview(incident) },
            onAskToResolve = { onAskToResolve(incident) },
            lineColor = lineColor
        )
        Spacer(modifier = Modifier.height(10.dp))
    }

    state.resolvingIncident?.let { incident ->
        ResolveDialog(
            incident = incident,
            note = state.resolutionNote,
            onNoteChanged = onNoteChanged,
            onConfirm = onConfirmResolve,
            onDismiss = onDismissResolve
        )
    }
}

@Composable
private fun IncidentCard(
    incident: IncidentReport,
    onStartReview: () -> Unit,
    onAskToResolve: () -> Unit,
    lineColor: Color = SignalPrimary
) {
    FormCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (incident.lineNumber.isNotBlank()) {
                    LinePlate(line = incident.lineNumber, color = lineColor, compact = true)
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = incident.category.label,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Placa ${incident.vehiclePlate} · ${DateFormats.dateTime(incident.timestamp)}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = incident.status.label, color = incidentColor(incident.status))
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(text = incident.description, fontSize = 13.sp, color = TextPrimary)

        if (incident.resolutionNote.isNotBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Resolución: ${incident.resolutionNote}",
                fontSize = 12.sp,
                color = StatusOk
            )
        }

        when (incident.status) {
            IncidentStatus.RECIBIDO -> {
                Spacer(modifier = Modifier.height(12.dp))
                ActionButton(
                    text = "Tomar caso",
                    color = StatusWarn,
                    contentColor = DarkBackground,
                    onClick = onStartReview
                )
            }

            IncidentStatus.EN_REVISION -> {
                Spacer(modifier = Modifier.height(12.dp))
                ActionButton(
                    text = "Resolver",
                    color = StatusOk,
                    contentColor = DarkBackground,
                    onClick = onAskToResolve
                )
            }

            IncidentStatus.RESUELTO -> Unit
        }
    }
}

@Composable
private fun ResolveDialog(
    incident: IncidentReport,
    note: String,
    onNoteChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceElevated,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                text = "Resolver reporte",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = "${incident.category.label} · Placa ${incident.vehiclePlate}",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                AppTextField(
                    value = note,
                    onValueChange = onNoteChanged,
                    label = "Nota de resolución (obligatoria)",
                    singleLine = false
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                enabled = note.isNotBlank(),
                modifier = Modifier.heightIn(min = 48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = StatusOk,
                    contentColor = DarkBackground,
                    disabledContainerColor = DarkSurfaceVariant,
                    disabledContentColor = TextMuted
                )
            ) {
                Text("Resolver", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancelar", color = TextSecondary, fontSize = 14.sp)
            }
        }
    )
}

// Versión anterior del chip de filtro: ya no se usa (ahora se usa FilterPill), se conserva sin cambios.
@Composable
private fun StatusFilterChip(
    label: String,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() },
        color = if (selected) color.copy(alpha = 0.2f) else DarkSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) color else BorderSubtle)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) color else TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}

private fun incidentColor(status: IncidentStatus): Color = when (status) {
    IncidentStatus.RECIBIDO -> StatusDanger
    IncidentStatus.EN_REVISION -> StatusWarn
    IncidentStatus.RESUELTO -> StatusOk
}