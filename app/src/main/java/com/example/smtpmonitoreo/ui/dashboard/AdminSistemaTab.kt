package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.BuildConfig
import com.example.smtpmonitoreo.data.model.LogLevel
import com.example.smtpmonitoreo.data.model.SystemLog
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.domain.DateFormats
import com.example.smtpmonitoreo.ui.components.ActionButton
import com.example.smtpmonitoreo.ui.components.CountBars
import com.example.smtpmonitoreo.ui.components.FilterPill
import com.example.smtpmonitoreo.ui.components.KpiCard
import com.example.smtpmonitoreo.ui.components.ListCard
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.components.StatusPill
import com.example.smtpmonitoreo.ui.theme.BorderSubtle
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurfaceVariant
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.StatusWarn
import com.example.smtpmonitoreo.ui.theme.TextMuted
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary
import com.example.smtpmonitoreo.ui.theme.accentColor

// ------------------------------------------------------------------
// TAB 3: MONITOREO TÉCNICO Y LOGS
// ------------------------------------------------------------------
@Composable
internal fun SistemaTab(
    state: AdminUiState,
    onLogFilterSelected: (LogLevel?) -> Unit,
    onSwitchRolePreview: (UserRole) -> Unit,
    onSeedDemoData: () -> Unit,
    onTestError: () -> Unit,
    onTestCrash: () -> Unit
) {
    val health = state.health

    SectionLabel("Estado del sistema")
    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        KpiCard(
            title = "Usuarios activos",
            value = "${health.activeUsers}/${health.totalUsers}",
            icon = Icons.Default.People,
            accentColor = SignalPrimary,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        KpiCard(
            title = "Unidades en ruta",
            value = "${health.unitsTransmitting}/${health.totalUnits}",
            icon = Icons.Default.DirectionsBus,
            accentColor = StatusOk,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
        KpiCard(
            title = "Reportes abiertos",
            value = "${health.openIncidents}",
            icon = Icons.Default.ReportProblem,
            accentColor = StatusWarn,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        )
    }

    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Cuentas suspendidas: ${health.suspendedUsers} · Errores en el registro: ${health.errorLogs}",
        fontSize = 12.sp,
        color = TextSecondary
    )

    Spacer(modifier = Modifier.height(24.dp))

    SectionLabel("Cuentas por rol")
    Spacer(modifier = Modifier.height(12.dp))
    CountBars(items = health.usersByRole, color = SignalPrimary)

    Spacer(modifier = Modifier.height(20.dp))
    HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))
    Spacer(modifier = Modifier.height(20.dp))

    SectionLabel("Registro de eventos (logs)")
    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FilterPill(
            label = "Todos",
            selected = state.logFilter == null,
            color = SignalPrimary,
            modifier = Modifier.weight(1f),
            onClick = { onLogFilterSelected(null) }
        )
        LogLevel.entries.forEach { level ->
            FilterPill(
                label = level.label,
                selected = state.logFilter == level,
                color = logColor(level),
                modifier = Modifier.weight(1f),
                onClick = { onLogFilterSelected(level) }
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    if (state.visibleLogs.isEmpty()) {
        Text(
            text = "No hay eventos con este filtro.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    state.visibleLogs.forEach { log -> LogRow(log) }
    Spacer(modifier = Modifier.height(6.dp))
    Text(
        text = "Cada cambio de rol o suspensión que hace un administrador se guarda como evento " +
                "de auditoría en Firestore (colección logs).",
        fontSize = 12.sp,
        color = TextMuted
    )

    // Solo en builds de depuración
    if (BuildConfig.DEMO_MODE) {
        Spacer(modifier = Modifier.height(24.dp))
        SectionLabel("Herramientas de depuración (solo debug)")
        Spacer(modifier = Modifier.height(10.dp))

        ActionButton(
            text = "Cargar datos de ejemplo en Firestore",
            color = SignalPrimary,
            contentColor = DarkBackground,
            onClick = onSeedDemoData
        )
        Spacer(modifier = Modifier.height(10.dp))
        ActionButton(
            text = "Registrar error de prueba (Crashlytics)",
            color = StatusWarn,
            contentColor = DarkBackground,
            onClick = onTestError
        )
        Spacer(modifier = Modifier.height(10.dp))
        ActionButton(
            text = "Forzar cierre de prueba (crash)",
            color = StatusDanger,
            contentColor = DarkBackground,
            onClick = onTestCrash
        )
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Previsualizar como:",
            fontSize = 12.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(UserRole.PASAJERO, UserRole.CHOFER, UserRole.ALCALDIA).forEach { role ->
                PreviewChip(
                    role = role,
                    modifier = Modifier.weight(1f),
                    onClick = { onSwitchRolePreview(role) }
                )
            }
        }
    }
}

@Composable
private fun LogRow(log: SystemLog) {
    ListCard {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = log.message,
                fontSize = 13.sp,
                color = TextPrimary
            )
            Text(
                text = "${log.source} · ${DateFormats.dateTime(log.timestamp)}",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusPill(text = log.level.label, color = logColor(log.level))
    }
}

@Composable
private fun PreviewChip(
    role: UserRole,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = DarkSurfaceVariant,
        border = BorderStroke(1.dp, role.accentColor.copy(alpha = 0.5f))
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            contentAlignment = androidx.compose.ui.Alignment.Center
        ) {
            Text(
                text = role.displayName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = role.accentColor,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

private fun logColor(level: LogLevel): Color = when (level) {
    LogLevel.INFO -> SignalPrimary
    LogLevel.WARN -> StatusWarn
    LogLevel.ERROR -> StatusDanger
}