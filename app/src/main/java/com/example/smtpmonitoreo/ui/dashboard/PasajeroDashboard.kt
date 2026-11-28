package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smtpmonitoreo.data.model.IncidentCategory
import com.example.smtpmonitoreo.data.model.IncidentReport
import com.example.smtpmonitoreo.data.model.IncidentStatus
import com.example.smtpmonitoreo.data.model.TransportUnit
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.domain.LaPazPlaces
import com.example.smtpmonitoreo.ui.components.DashboardTopBar
import com.example.smtpmonitoreo.ui.components.DropdownSelector
import com.example.smtpmonitoreo.ui.components.ConnectionBanner
import com.example.smtpmonitoreo.ui.components.SmtpMapView
import com.example.smtpmonitoreo.ui.theme.*
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.toArgb
import com.example.smtpmonitoreo.ui.components.MapPin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import com.example.smtpmonitoreo.ui.components.LinePlate
import com.example.smtpmonitoreo.ui.components.routeColor

@Composable
fun PasajeroDashboard(
    user: UserAccount,
    onLogout: () -> Unit,
    viewModel: PasajeroViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        DashboardTopBar(
            user = user,
            role = UserRole.PASAJERO,
            onLogout = onLogout
        )

        // Banner de Conectividad (RNF-18)
        ConnectionBanner()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (state.tab) {
                PasajeroTab.MAPA -> MapaTab(
                    state = state,
                    onUnitSelected = viewModel::onUnitSelected,
                    onReportUnit = viewModel::reportSelectedUnit
                )

                PasajeroTab.RUTAS -> ScrollContent {
                    RutasTab(
                        state = state,
                        onOriginSelected = viewModel::onOriginSelected,
                        onDestinationSelected = viewModel::onDestinationSelected,
                        onSearch = viewModel::searchRoute
                    )
                }

                PasajeroTab.REPORTAR -> ScrollContent {
                    ReportarTab(
                        state = state,
                        onCategorySelected = viewModel::onCategorySelected,
                        onPlateChanged = viewModel::onPlateChanged,
                        onDescriptionChanged = viewModel::onDescriptionChanged,
                        onSubmit = viewModel::submitReport
                    )
                }
            }
        }

        PasajeroBottomBar(
            selected = state.tab,
            onSelect = viewModel::onTabSelected
        )
    }
}

/** Contenido con scroll para las pestañas que no son el mapa. */
@Composable
private fun ScrollContent(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        content()
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private data class PasajeroTabSpec(val tab: PasajeroTab, val label: String, val icon: ImageVector)

private val pasajeroTabs = listOf(
    PasajeroTabSpec(PasajeroTab.MAPA, "Mapa en vivo", Icons.Default.Map),
    PasajeroTabSpec(PasajeroTab.RUTAS, "Buscar ruta", Icons.Default.Search),
    PasajeroTabSpec(PasajeroTab.REPORTAR, "Reportar", Icons.Default.ReportProblem)
)

/** Navegación principal abajo, al alcance del pulgar. El acento es el del rol Pasajero. */
@Composable
private fun PasajeroBottomBar(
    selected: PasajeroTab,
    onSelect: (PasajeroTab) -> Unit
) {
    Column {
        HorizontalDivider(color = CyberBorder)
        NavigationBar(
            containerColor = DarkSurface,
            tonalElevation = 0.dp
        ) {
            pasajeroTabs.forEach { spec ->
                NavigationBarItem(
                    selected = selected == spec.tab,
                    onClick = { onSelect(spec.tab) },
                    icon = { Icon(imageVector = spec.icon, contentDescription = null) },
                    label = { Text(text = spec.label, fontSize = 12.sp, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RolePasajeroColor,
                        selectedTextColor = RolePasajeroColor,
                        indicatorColor = RolePasajeroColor.copy(alpha = 0.16f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    }
}

// ------------------------------------------------------------------
// TAB 1: MAPA EN VIVO Y ETA (RF-10, RF-14)
// ------------------------------------------------------------------
@Composable
private fun MapaTab(
    state: PasajeroUiState,
    onUnitSelected: (TransportUnit) -> Unit,
    onReportUnit: () -> Unit
) {
    val unit = state.selectedUnit
    // Color de la placa: el de la ruta oficial de esa línea (si existe)
    val lineColor = unit
        ?.let { u -> state.routes.firstOrNull { it.lineNumber == u.lineNumber }?.colorHex }
        ?.let { routeColor(it) }
        ?: SignalPrimary

    Box(modifier = Modifier.fillMaxSize()) {
        SmtpMapView(
            units = state.units,
            routes = state.routes,
            selectedUnit = state.selectedUnit,
            onUnitSelected = onUnitSelected,
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            if (unit == null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = DarkSurface,
                    border = BorderStroke(1.dp, CyberBorder)
                ) {
                    Text(
                        text = "No hay unidades transmitiendo en este momento.",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                UnitCard(
                    unit = unit,
                    etaMinutes = state.etaMinutes,
                    stopName = state.origin,
                    onReport = onReportUnit,
                    lineColor = lineColor
                )
            }
        }
    }
}

@Composable
private fun UnitCard(
    unit: TransportUnit,
    etaMinutes: Int?,
    stopName: String,
    onReport: () -> Unit,
    lineColor: Color = SignalPrimary
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, CyberBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Identidad de la unidad: placa de línea + matrícula
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinePlate(line = unit.lineNumber, color = lineColor)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = unit.plate,
                        fontFamily = SmtpNumeric,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = TextPrimary
                    )
                    Text(
                        text = "${unit.vehicleType} · ${unit.syndicate}",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ETA hacia tu parada (el origen elegido en "Buscar ruta") — RF-14
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Llega a $stopName",
                    fontSize = 14.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = etaMinutes?.let { "$it min" } ?: "—",
                    fontFamily = SmtpNumeric,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = TextPrimary
                )
            }

            Text(
                text = "Chofer: ${unit.driverName} · ${unit.speedKmh.toInt()} km/h",
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            TextButton(
                onClick = onReport,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ReportProblem,
                    contentDescription = null,
                    tint = StatusDanger,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reportar esta unidad", color = StatusDanger, fontSize = 13.sp)
            }
        }
    }
}
// ------------------------------------------------------------------
// TAB 2: BÚSQUEDA DE RUTAS POR ORIGEN Y DESTINO (RF-13)
// ------------------------------------------------------------------
@Composable
private fun RutasTab(
    state: PasajeroUiState,
    onOriginSelected: (String) -> Unit,
    onDestinationSelected: (String) -> Unit,
    onSearch: () -> Unit
) {
    SectionLabel("BUSCADOR DE RUTAS PACEÑAS", CyberCyan)
    Spacer(modifier = Modifier.height(12.dp))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CyberBorder, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Punto de Origen (tu parada)", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            DropdownSelector(
                value = state.origin,
                options = LaPazPlaces.names,
                onSelect = onOriginSelected
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text("Punto de Destino", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            DropdownSelector(
                value = state.destination,
                options = LaPazPlaces.names,
                onSelect = onDestinationSelected
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSearch,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    tint = DarkBackground,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ENCONTRAR MINIBÚS / RUTA",
                    color = DarkBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    state.searchMessage?.let { message ->
        Text(
            text = message,
            fontSize = 12.sp,
            color = CyberAmber,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }

    state.searchResult?.let { result ->
        SectionLabel("RUTA RECOMENDADA", CyberEmerald)
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, CyberEmerald.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = result.route.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Bs ${"%.2f".format(result.route.tariffBs)}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CyberEmerald
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tu recorrido (${result.stopsInOrder.size} paradas): " +
                            result.stopsInOrder.joinToString(" ➔ "),
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        val pins = remember(state.origin, state.destination) {
            listOfNotNull(
                LaPazPlaces.find(state.origin)?.let { MapPin("A", it.first, it.second, CyberEmerald.toArgb()) },
                LaPazPlaces.find(state.destination)?.let { MapPin("B", it.first, it.second, CyberRose.toArgb()) }
            )
        }
        SmtpMapView(
            units = state.units,
            routes = state.routes,
            highlightedRouteId = result.route.id,
            pins = pins,
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
        )
    }
}

// ------------------------------------------------------------------
// TAB 3: REPORTAR INCIDENTE (RF-18, RF-19)
// ------------------------------------------------------------------
@Composable
private fun ReportarTab(
    state: PasajeroUiState,
    onCategorySelected: (IncidentCategory) -> Unit,
    onPlateChanged: (String) -> Unit,
    onDescriptionChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    SectionLabel("FORMULARIO DE DENUNCIA E INCIDENTES", CyberRose)
    Spacer(modifier = Modifier.height(12.dp))

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CyberRose.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = DarkSurface
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Tipo de Incidente", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            DropdownSelector(
                value = state.reportCategory.label,
                options = IncidentCategory.entries.map { it.label },
                onSelect = { label ->
                    IncidentCategory.entries.firstOrNull { it.label == label }
                        ?.let(onCategorySelected)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.reportPlate,
                onValueChange = onPlateChanged,
                label = { Text("Placa del Minibús (Ej: 4521-FGH)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberRose,
                    unfocusedBorderColor = CyberBorder
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = state.reportDescription,
                onValueChange = onDescriptionChanged,
                label = { Text("Descripción del incidente") },
                maxLines = 4,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CyberRose,
                    unfocusedBorderColor = CyberBorder
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onSubmit,
                enabled = !state.isSending,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CyberRose)
            ) {
                if (state.isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = TextPrimary
                    )
                } else {
                    Text(
                        text = "ENVIAR DENUNCIA A LA ALCALDÍA",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            state.reportError?.let { error ->
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = error,
                    fontSize = 12.sp,
                    color = CyberRose,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.reportSent) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (state.reportQueued) {
                        "Sin conexión: tu reporte se enviará automáticamente al recuperar la señal."
                    } else {
                        "¡Reporte enviado exitosamente a la Alcaldía!"
                    },
                    fontSize = 12.sp,
                    color = if (state.reportQueued) CyberAmber else CyberEmerald,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Historial de reportes del usuario (RF-19)
    SectionLabel("MIS REPORTES (${state.myIncidents.size})", TextSecondary)
    Spacer(modifier = Modifier.height(10.dp))

    if (state.myIncidents.isEmpty()) {
        Text(
            text = "Aún no has enviado reportes.",
            fontSize = 12.sp,
            color = TextSecondary
        )
    } else {
        state.myIncidents.forEach { incident -> IncidentRow(incident) }
    }
}

@Composable
private fun IncidentRow(incident: IncidentReport) {
    val statusColor = incidentStatusColor(incident.status)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .border(1.dp, CyberBorder, RoundedCornerShape(14.dp)),
        shape = RoundedCornerShape(14.dp),
        color = DarkSurface
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${incident.category.label} | Placa: ${incident.vehiclePlate}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = incident.description,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = statusColor.copy(alpha = 0.2f)
            ) {
                Text(
                    text = incident.status.label,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun incidentStatusColor(status: IncidentStatus): Color = when (status) {
    IncidentStatus.RESUELTO -> CyberEmerald
    IncidentStatus.EN_REVISION -> CyberAmber
    IncidentStatus.RECIBIDO -> CyberRose
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = color,
        letterSpacing = 1.2.sp
    )
}