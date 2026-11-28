package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.domain.LaPazPlaces
import com.example.smtpmonitoreo.domain.RouteDraft
import com.example.smtpmonitoreo.domain.UnitDraft
import com.example.smtpmonitoreo.domain.VehicleTypes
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
// TAB 2: GESTIÓN DE RUTAS, UNIDADES Y CHOFERES (RF-40, RF-41)
// ------------------------------------------------------------------
@Composable
internal fun GestionTab(
    state: AlcaldiaUiState,
    onRouteDraftChanged: (RouteDraft) -> Unit,
    onSaveRoute: () -> Unit,
    onUnitDraftChanged: (UnitDraft) -> Unit,
    onSaveUnit: () -> Unit
) {
    RouteSection(state, onRouteDraftChanged, onSaveRoute)
    Spacer(modifier = Modifier.height(28.dp))
    UnitSection(state, onUnitDraftChanged, onSaveUnit)
}

@Composable
private fun RouteSection(
    state: AlcaldiaUiState,
    onChange: (RouteDraft) -> Unit,
    onSave: () -> Unit
) {
    val d = state.routeDraft

    SectionLabel("Registrar nueva ruta oficial")
    Spacer(modifier = Modifier.height(10.dp))

    FormCard {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppTextField(
                value = d.lineNumber,
                onValueChange = { onChange(d.copy(lineNumber = it)) },
                label = "Número de línea",
                modifier = Modifier.weight(1f)
            )
            AppTextField(
                value = d.tariff,
                onValueChange = { onChange(d.copy(tariff = it)) },
                label = "Tarifa (Bs)",
                keyboardType = KeyboardType.Decimal,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        AppTextField(
            value = d.name,
            onValueChange = { onChange(d.copy(name = it)) },
            label = "Nombre (ej: Línea 102)"
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppTextField(
                value = d.origin,
                onValueChange = { onChange(d.copy(origin = it)) },
                label = "Origen",
                modifier = Modifier.weight(1f)
            )
            AppTextField(
                value = d.destination,
                onValueChange = { onChange(d.copy(destination = it)) },
                label = "Destino",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        AppTextField(
            value = d.stops,
            onValueChange = { onChange(d.copy(stops = it)) },
            label = "Paradas intermedias"
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Separa las paradas con comas. El trazado en el mapa usa los lugares conocidos: " +
                    "${LaPazPlaces.names.joinToString(", ")}.",
            fontSize = 12.sp,
            color = TextSecondary
        )
        FormError(state.routeError)
        Spacer(modifier = Modifier.height(14.dp))
        ActionButton(
            text = "Guardar ruta municipal",
            color = SignalPrimary,
            contentColor = DarkBackground,
            onClick = onSave
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    SectionLabel("Rutas municipales vigentes (${state.routes.size})")
    Spacer(modifier = Modifier.height(10.dp))

    state.routes.forEach { route ->
        ListCard {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinePlate(line = route.lineNumber, color = routeColor(route.colorHex), compact = true)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = route.name,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${route.origin} ➔ ${route.destination} · ${route.stops.size} paradas",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    if (route.waypoints.size < 2) {
                        Text(
                            text = "Sin trazado en el mapa",
                            fontSize = 12.sp,
                            color = StatusWarn
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Bs ${"%.2f".format(route.tariffBs)}",
                fontFamily = SmtpNumeric,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun UnitSection(
    state: AlcaldiaUiState,
    onChange: (UnitDraft) -> Unit,
    onSave: () -> Unit
) {
    val d = state.unitDraft

    SectionLabel("Registrar unidad y chofer")
    Spacer(modifier = Modifier.height(10.dp))

    FormCard {
        AppTextField(
            value = d.plate,
            onValueChange = { onChange(d.copy(plate = it.uppercase().take(10))) },
            label = "Placa (ej: 4521-FGH)"
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Línea", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                DropdownSelector(
                    value = d.lineNumber.ifBlank { "Seleccionar" },
                    options = state.routes.map { it.lineNumber },
                    onSelect = { onChange(d.copy(lineNumber = it)) }
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Tipo de vehículo", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                DropdownSelector(
                    value = d.vehicleType,
                    options = VehicleTypes.all,
                    onSelect = { onChange(d.copy(vehicleType = it)) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        AppTextField(
            value = d.syndicate,
            onValueChange = { onChange(d.copy(syndicate = it)) },
            label = "Sindicato o asociación"
        )
        Spacer(modifier = Modifier.height(10.dp))
        AppTextField(
            value = d.driverName,
            onValueChange = { onChange(d.copy(driverName = it)) },
            label = "Nombre del chofer"
        )
        FormError(state.unitError)
        Spacer(modifier = Modifier.height(14.dp))
        ActionButton(
            text = "Registrar unidad",
            color = SignalPrimary,
            contentColor = DarkBackground,
            onClick = onSave
        )
    }

    Spacer(modifier = Modifier.height(20.dp))

    SectionLabel("Unidades registradas (${state.units.size})")
    Spacer(modifier = Modifier.height(10.dp))

    state.units.sortedBy { it.plate }.forEach { unit ->
        val lineColor = state.routes
            .firstOrNull { it.lineNumber == unit.lineNumber }
            ?.colorHex
            ?.let { routeColor(it) }
            ?: SignalPrimary

        ListCard {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LinePlate(line = unit.lineNumber, color = lineColor, compact = true)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = unit.plate,
                        fontFamily = SmtpNumeric,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "${unit.vehicleType} · ${unit.driverName} · ${unit.syndicate}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (unit.isTransmitting) {
                StatusPill(text = "En ruta", color = StatusOk)
            } else {
                StatusPill(text = "Inactiva", color = TextSecondary)
            }
        }
    }
}