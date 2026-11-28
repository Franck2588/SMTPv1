package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.smtpmonitoreo.ui.components.ActionButton
import com.example.smtpmonitoreo.ui.components.AppTextField
import com.example.smtpmonitoreo.ui.components.ConnectionBanner
import com.example.smtpmonitoreo.ui.components.DashboardTopBar
import com.example.smtpmonitoreo.ui.components.DropdownSelector
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.FormError
import com.example.smtpmonitoreo.ui.components.LinePlate
import com.example.smtpmonitoreo.ui.components.ListCard
import com.example.smtpmonitoreo.ui.components.MapPin
import com.example.smtpmonitoreo.ui.components.NoticeBanner
import com.example.smtpmonitoreo.ui.components.SmtpMapView
import com.example.smtpmonitoreo.ui.components.StatusPill
import com.example.smtpmonitoreo.ui.components.routeColor
import com.example.smtpmonitoreo.ui.theme.BorderSubtle
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurface
import com.example.smtpmonitoreo.ui.theme.Motion
import com.example.smtpmonitoreo.ui.theme.RolePasajeroColor
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.StatusWarn
import com.example.smtpmonitoreo.ui.theme.TextMuted
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary
import org.koin.compose.viewmodel.koinViewModel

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

        AnimatedContent(
            targetState = state.tab,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = { fadeIn(Motion.state()) togetherWith fadeOut(Motion.exit()) },
            label = "pasajeroTab"
        ) { tab ->
            when (tab) {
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
        HorizontalDivider(color = BorderSubtle)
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
                    border = BorderStroke(1.dp, BorderSubtle)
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
        border = BorderStroke(1.dp, BorderSubtle)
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
    SectionLabel("Buscar ruta", TextSecondary)
    Spacer(modifier = Modifier.height(12.dp))

    FormCard {
        Text("Punto de origen (tu parada)", fontSize = 12.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        DropdownSelector(
            value = state.origin,
            options = LaPazPlaces.names,
            onSelect = onOriginSelected
        )

        Spacer(modifier = Modifier.height(14.dp))

        Text("Punto de destino", fontSize = 12.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        DropdownSelector(
            value = state.destination,
            options = LaPazPlaces.names,
            onSelect = onDestinationSelected
        )

        Spacer(modifier = Modifier.height(16.dp))

        ActionButton(
            text = "Buscar minibús o ruta",
            color = SignalPrimary,
            contentColor = DarkBackground,
            onClick = onSearch
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    state.searchMessage?.let { message ->
        NoticeBanner(text = message, color = StatusWarn)
        Spacer(modifier = Modifier.height(12.dp))
    }

    state.searchResult?.let { result ->
        SectionLabel("Ruta recomendada", TextSecondary)
        Spacer(modifier = Modifier.height(8.dp))

        FormCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                LinePlate(
                    line = result.route.lineNumber,
                    color = routeColor(result.route.colorHex)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = result.route.name,
                    fontSize = 13.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Bs ${"%.2f".format(result.route.tariffBs)}",
                    fontFamily = SmtpNumeric,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Tu recorrido · ${result.stopsInOrder.size} paradas",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Paradas en orden: origen en verde y destino en rojo, igual que los puntos A y B del mapa
            val stops = result.stopsInOrder
            stops.forEachIndexed { index, stop ->
                val isEdge = index == 0 || index == stops.lastIndex
                val dotColor = when (index) {
                    0 -> StatusOk
                    stops.lastIndex -> StatusDanger
                    else -> TextMuted
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = stop,
                        fontSize = 14.sp,
                        fontWeight = if (isEdge) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (isEdge) TextPrimary else TextSecondary,
                        modifier = Modifier.weight(1f)
                    )
                    if (isEdge) {
                        Text(
                            text = if (index == 0) "Origen" else "Destino",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        val pins = remember(state.origin, state.destination) {
            listOfNotNull(
                LaPazPlaces.find(state.origin)?.let { MapPin("A", it.first, it.second, StatusOk.toArgb()) },
                LaPazPlaces.find(state.destination)?.let { MapPin("B", it.first, it.second, StatusDanger.toArgb()) }
            )
        }
        SmtpMapView(
            units = state.units,
            routes = state.routes,
            highlightedRouteId = result.route.id,
            pins = pins,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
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
    SectionLabel("Reportar un incidente", TextSecondary)
    Spacer(modifier = Modifier.height(12.dp))

    FormCard {
        Text("Tipo de incidente", fontSize = 12.sp, color = TextSecondary)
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

        AppTextField(
            value = state.reportPlate,
            onValueChange = onPlateChanged,
            label = "Placa del minibús (ej: 4521-FGH)"
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppTextField(
            value = state.reportDescription,
            onValueChange = onDescriptionChanged,
            label = "Descripción del incidente",
            singleLine = false
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onSubmit,
            enabled = !state.isSending,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SignalPrimary,
                contentColor = DarkBackground,
                // Mientras se envía el botón sigue visible, con el indicador de progreso
                disabledContainerColor = SignalPrimary.copy(alpha = 0.7f),
                disabledContentColor = DarkBackground
            )
        ) {
            if (state.isSending) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = DarkBackground
                )
            } else {
                Text(
                    text = "Enviar denuncia a la Alcaldía",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
            }
        }

        FormError(state.reportError)

        if (state.reportSent) {
            Spacer(modifier = Modifier.height(10.dp))
            NoticeBanner(
                text = if (state.reportQueued) {
                    "Sin conexión: tu reporte se enviará automáticamente al recuperar la señal."
                } else {
                    "¡Reporte enviado exitosamente a la Alcaldía!"
                },
                color = if (state.reportQueued) StatusWarn else StatusOk
            )
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    // Historial de reportes del usuario (RF-19)
    SectionLabel("Mis reportes (${state.myIncidents.size})", TextSecondary)
    Spacer(modifier = Modifier.height(10.dp))

    if (state.myIncidents.isEmpty()) {
        Text(
            text = "Aún no has enviado reportes.",
            fontSize = 13.sp,
            color = TextSecondary
        )
    } else {
        state.myIncidents.forEach { incident -> IncidentRow(incident) }
    }
}

@Composable
private fun IncidentRow(incident: IncidentReport) {
    ListCard {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "${incident.category.label} · ${incident.vehiclePlate}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            Text(
                text = incident.description,
                fontSize = 12.sp,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        StatusPill(text = incident.status.label, color = incidentStatusColor(incident.status))
    }
}

private fun incidentStatusColor(status: IncidentStatus): Color = when (status) {
    IncidentStatus.RESUELTO -> StatusOk
    IncidentStatus.EN_REVISION -> StatusWarn
    IncidentStatus.RECIBIDO -> StatusDanger
}

@Composable
private fun SectionLabel(text: String, color: Color) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = color,
        letterSpacing = 0.4.sp
    )
}