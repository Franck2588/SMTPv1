package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import com.example.smtpmonitoreo.data.model.RouteModel
import com.example.smtpmonitoreo.data.model.TransportUnit
import com.example.smtpmonitoreo.domain.VehicleTypes
import com.example.smtpmonitoreo.ui.components.ActionButton
import com.example.smtpmonitoreo.ui.components.AppTextField
import com.example.smtpmonitoreo.ui.components.ConfirmDeleteDialog
import com.example.smtpmonitoreo.ui.components.DropdownSelector
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.FormError
import com.example.smtpmonitoreo.ui.components.LinePlate
import com.example.smtpmonitoreo.ui.components.ListCard
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.components.StatusPill
import com.example.smtpmonitoreo.ui.components.routeColor
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurfaceVariant
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary

// ------------------------------------------------------------------
// TAB 2 (ADMIN): CATÁLOGO · EDITAR / ELIMINAR RUTAS Y UNIDADES
// ------------------------------------------------------------------
@Composable
internal fun CatalogoTab(state: AdminUiState, viewModel: AdminViewModel) {
    RoutesSection(state, viewModel)
    Spacer(modifier = Modifier.height(28.dp))
    UnitsSection(state, viewModel)

    state.deletingRoute?.let { route ->
        ConfirmDeleteDialog(
            title = "Eliminar ruta",
            message = "¿Eliminar la línea ${route.lineNumber} (${route.origin} ➔ ${route.destination})? " +
                    "Esta acción no se puede deshacer.",
            onConfirm = viewModel::confirmDeleteRoute,
            onDismiss = viewModel::dismissDeleteRoute
        )
    }
    state.deletingUnit?.let { unit ->
        ConfirmDeleteDialog(
            title = "Eliminar unidad",
            message = "¿Eliminar la unidad ${unit.plate} (línea ${unit.lineNumber})? " +
                    "Esta acción no se puede deshacer.",
            onConfirm = viewModel::confirmDeleteUnit,
            onDismiss = viewModel::dismissDeleteUnit
        )
    }
}

// ---------- Rutas ----------

@Composable
private fun RoutesSection(state: AdminUiState, vm: AdminViewModel) {
    SectionLabel("Rutas oficiales (${state.routes.size})")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Una ruta solo se puede eliminar, o cambiar de número de línea, si no tiene unidades registradas.",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (state.routes.isEmpty()) {
        Text("Aún no hay rutas registradas.", fontSize = 13.sp, color = TextSecondary)
    }

    state.routes.sortedBy { it.lineNumber }.forEach { route ->
        if (state.editingRoute?.id == route.id) {
            RouteEditForm(state, vm)
        } else {
            RouteRow(route, onEdit = { vm.startEditRoute(route) }, onDelete = { vm.askDeleteRoute(route) })
        }
    }
}

@Composable
private fun RouteRow(route: RouteModel, onEdit: () -> Unit, onDelete: () -> Unit) {
    ListCard {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                RowActions(onEdit, onDelete)
            }
        }
    }
}

@Composable
private fun RouteEditForm(state: AdminUiState, vm: AdminViewModel) {
    val d = state.routeDraft
    val onChange = vm::onRouteDraftChanged

    FormCard(
        modifier = Modifier.padding(vertical = 4.dp),
        borderColor = SignalPrimary.copy(alpha = 0.5f)
    ) {
        SectionLabel("Editando línea ${state.editingRoute?.lineNumber.orEmpty()}")
        Spacer(modifier = Modifier.height(10.dp))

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
            label = "Nombre de la ruta"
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
            text = "Separa las paradas con comas.",
            fontSize = 12.sp,
            color = TextSecondary
        )
        FormError(state.routeError)
        Spacer(modifier = Modifier.height(14.dp))
        EditButtons(onCancel = vm::cancelEditRoute, onSave = vm::saveRoute)
    }
}

// ---------- Unidades ----------

@Composable
private fun UnitsSection(state: AdminUiState, vm: AdminViewModel) {
    SectionLabel("Unidades registradas (${state.units.size})")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Una unidad solo se puede eliminar si no está transmitiendo ni asignada a un chofer.",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (state.units.isEmpty()) {
        Text("Aún no hay unidades registradas.", fontSize = 13.sp, color = TextSecondary)
    }

    state.units.sortedBy { it.plate }.forEach { unit ->
        if (state.editingUnit?.plate == unit.plate) {
            UnitEditForm(state, vm)
        } else {
            val lineColor = state.routes
                .firstOrNull { it.lineNumber == unit.lineNumber }
                ?.colorHex
                ?.let { routeColor(it) }
                ?: SignalPrimary
            UnitRow(
                unit = unit,
                onEdit = { vm.startEditUnit(unit) },
                onDelete = { vm.askDeleteUnit(unit) },
                lineColor = lineColor
            )
        }
    }
}

@Composable
private fun UnitRow(
    unit: TransportUnit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    lineColor: Color = SignalPrimary
) {
    ListCard {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
                Spacer(modifier = Modifier.width(8.dp))
                if (unit.isTransmitting) StatusPill("En ruta", StatusOk)
                else StatusPill("Inactiva", TextSecondary)
            }
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                RowActions(onEdit, onDelete)
            }
        }
    }
}

@Composable
private fun UnitEditForm(state: AdminUiState, vm: AdminViewModel) {
    val d = state.unitDraft
    val onChange = vm::onUnitDraftChanged

    FormCard(
        modifier = Modifier.padding(vertical = 4.dp),
        borderColor = SignalPrimary.copy(alpha = 0.5f)
    ) {
        SectionLabel("Editando unidad ${d.plate}")
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "La placa no se puede cambiar: identifica a la unidad.",
            fontSize = 12.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Línea", fontSize = 12.sp, color = TextSecondary)
                Spacer(modifier = Modifier.height(6.dp))
                DropdownSelector(
                    value = d.lineNumber.ifBlank { "Seleccionar" },
                    options = state.routes.map { it.lineNumber }.sorted(),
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
        EditButtons(onCancel = vm::cancelEditUnit, onSave = vm::saveUnit)
    }
}

// ---------- Piezas comunes ----------

@Composable
private fun RowActions(onEdit: () -> Unit, onDelete: () -> Unit) {
    Row {
        TextButton(onClick = onEdit, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Editar", fontSize = 13.sp, color = SignalPrimary)
        }
        TextButton(onClick = onDelete, modifier = Modifier.heightIn(min = 48.dp)) {
            Text("Eliminar", fontSize = 13.sp, color = StatusDanger)
        }
    }
}

@Composable
internal fun EditButtons(onCancel: () -> Unit, onSave: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ActionButton(
            text = "Cancelar",
            color = DarkSurfaceVariant,
            contentColor = TextSecondary,
            modifier = Modifier.weight(1f),
            onClick = onCancel
        )
        ActionButton(
            text = "Guardar",
            color = SignalPrimary,
            contentColor = DarkBackground,
            modifier = Modifier.weight(1f),
            onClick = onSave
        )
    }
}