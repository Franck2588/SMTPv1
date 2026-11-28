package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AltRoute
import androidx.compose.material.icons.filled.AssignmentLate
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.EditRoad
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.ui.components.ConnectionBanner
import com.example.smtpmonitoreo.ui.components.CountBars
import com.example.smtpmonitoreo.ui.components.DashboardTopBar
import com.example.smtpmonitoreo.ui.components.DropdownSelector
import com.example.smtpmonitoreo.ui.components.NoticeBanner
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.components.SmtpMapView
import com.example.smtpmonitoreo.ui.theme.BorderSubtle
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurface
import com.example.smtpmonitoreo.ui.theme.Motion
import com.example.smtpmonitoreo.ui.theme.RoleAlcaldiaColor
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.StatusWarn
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary
import org.koin.compose.viewmodel.koinViewModel

private data class TabSpec(val tab: AlcaldiaTab, val label: String, val icon: ImageVector)

private val alcaldiaTabs = listOf(
    TabSpec(AlcaldiaTab.SUPERVISION, "Supervisión", Icons.Default.Map),
    TabSpec(AlcaldiaTab.GESTION, "Gestión", Icons.Default.EditRoad),
    TabSpec(AlcaldiaTab.INCIDENTES, "Incidentes", Icons.Default.ReportProblem),
    TabSpec(AlcaldiaTab.FISCALIZACION, "Fiscalización", Icons.Default.AssignmentLate)
)

@Composable
fun AlcaldiaDashboard(
    user: UserAccount,
    onLogout: () -> Unit,
    viewModel: AlcaldiaViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        DashboardTopBar(
            user = user,
            role = UserRole.ALCALDIA,
            onLogout = onLogout
        )

        // Banner de Conectividad (RNF-18)
        ConnectionBanner()

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            AnimatedContent(
                targetState = state.notice,
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = { fadeIn(Motion.enter()) togetherWith fadeOut(Motion.exit()) },
                label = "notice"
            ) { notice ->
                if (notice != null) {
                    Column {
                        NoticeBanner(
                            text = notice.text,
                            color = if (notice.isError) StatusDanger else StatusOk
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }

            AnimatedContent(
                targetState = state.tab,
                modifier = Modifier.fillMaxWidth(),
                transitionSpec = { fadeIn(Motion.state()) togetherWith fadeOut(Motion.exit()) },
                label = "alcaldiaTab"
            ) { tab ->
                Column {
                    when (tab) {
                        AlcaldiaTab.SUPERVISION -> SupervisionTab(
                            state = state,
                            onLineFilterSelected = viewModel::onLineFilterSelected
                        )

                        AlcaldiaTab.GESTION -> GestionTab(
                            state = state,
                            onRouteDraftChanged = viewModel::onRouteDraftChanged,
                            onSaveRoute = viewModel::saveRoute,
                            onUnitDraftChanged = viewModel::onUnitDraftChanged,
                            onSaveUnit = viewModel::saveUnit
                        )

                        AlcaldiaTab.INCIDENTES -> IncidentesTab(
                            state = state,
                            onFilterSelected = viewModel::onIncidentFilterSelected,
                            onStartReview = viewModel::startReview,
                            onAskToResolve = viewModel::askToResolve,
                            onNoteChanged = viewModel::onResolutionNoteChanged,
                            onConfirmResolve = viewModel::confirmResolve,
                            onDismissResolve = viewModel::dismissResolve
                        )

                        AlcaldiaTab.FISCALIZACION -> FiscalizacionTab(
                            state = state,
                            onDraftChanged = viewModel::onInfractionDraftChanged,
                            onSave = viewModel::saveInfraction,
                            onMarkPaid = viewModel::markInfractionPaid
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        AlcaldiaBottomBar(
            selected = state.tab,
            onSelect = viewModel::onTabSelected
        )
    }
}

/** Navegación principal abajo, al alcance del pulgar. El acento es el del rol Alcaldía. */
@Composable
private fun AlcaldiaBottomBar(
    selected: AlcaldiaTab,
    onSelect: (AlcaldiaTab) -> Unit
) {
    Column {
        HorizontalDivider(color = BorderSubtle)
        NavigationBar(
            containerColor = DarkSurface,
            tonalElevation = 0.dp
        ) {
            alcaldiaTabs.forEach { spec ->
                NavigationBarItem(
                    selected = selected == spec.tab,
                    onClick = { onSelect(spec.tab) },
                    icon = { Icon(imageVector = spec.icon, contentDescription = null) },
                    label = {
                        Text(
                            text = spec.label,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RoleAlcaldiaColor,
                        selectedTextColor = RoleAlcaldiaColor,
                        indicatorColor = RoleAlcaldiaColor.copy(alpha = 0.16f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    }
}

// ------------------------------------------------------------------
// TAB 1: SUPERVISIÓN EN MAPA GENERAL Y ESTADÍSTICAS (RF-42, reportes)
// ------------------------------------------------------------------
@Composable
internal fun SupervisionTab(
    state: AlcaldiaUiState,
    onLineFilterSelected: (String) -> Unit
) {
    // Resumen: tres indicadores en una sola franja
    KpiStrip(
        activeUnits = state.stats.activeUnits,
        routes = state.routes.size,
        incidentsToday = state.stats.incidentsToday
    )

    Spacer(modifier = Modifier.height(16.dp))

    DropdownSelector(
        value = "Línea: ${state.lineFilter ?: ALL_LINES}",
        options = state.lineOptions,
        onSelect = onLineFilterSelected
    )

    Spacer(modifier = Modifier.height(10.dp))

    SmtpMapView(
        units = state.filteredUnits,
        routes = state.routes,
        modifier = Modifier
            .fillMaxWidth()
            .height(300.dp)
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Estadísticas: secciones separadas por divisores, sin cajas
    SectionLabel("Incidencias por categoría")
    Spacer(modifier = Modifier.height(12.dp))
    CountBars(items = state.stats.incidentsByCategory, color = StatusDanger)

    SectionDivider()

    SectionLabel("Líneas críticas (más incidencias)")
    Spacer(modifier = Modifier.height(12.dp))
    CountBars(items = state.stats.incidentsByLine, color = StatusWarn)

    SectionDivider()

    SectionLabel("Frecuencia: unidades activas por línea")
    Spacer(modifier = Modifier.height(12.dp))
    CountBars(
        items = state.stats.activeUnitsByLine,
        color = SignalPrimary,
        emptyText = "No hay unidades transmitiendo."
    )
}

@Composable
private fun SectionDivider() {
    Spacer(modifier = Modifier.height(20.dp))
    HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))
    Spacer(modifier = Modifier.height(20.dp))
}

/** Tres indicadores en una franja, separados por divisores. */
@Composable
private fun KpiStrip(
    activeUnits: Int,
    routes: Int,
    incidentsToday: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .padding(vertical = 14.dp)
                .height(IntrinsicSize.Min)
        ) {
            KpiCell(
                title = "Unidades activas",
                value = "$activeUnits",
                icon = Icons.Default.DirectionsBus,
                accentColor = StatusOk,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(color = BorderSubtle.copy(alpha = 0.5f))
            KpiCell(
                title = "Rutas oficiales",
                value = "$routes",
                icon = Icons.Default.AltRoute,
                accentColor = SignalPrimary,
                modifier = Modifier.weight(1f)
            )
            VerticalDivider(color = BorderSubtle.copy(alpha = 0.5f))
            KpiCell(
                title = "Reportes hoy",
                value = "$incidentsToday",
                icon = Icons.Default.Warning,
                accentColor = StatusWarn,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun KpiCell(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .semantics(mergeDescendants = true) { },   // TalkBack lo lee como un solo dato
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,   // el título ya describe el indicador
            tint = accentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontFamily = SmtpNumeric,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Text(
            text = title,
            fontSize = 11.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// Versión anterior de la tarjeta de indicador: ya no se usa, se conserva sin cambios.
@Composable
private fun KpiCard(
    title: String,
    count: String,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp)),
        color = DarkSurface
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = count,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = title,
                fontSize = 10.sp,
                color = TextSecondary,
                maxLines = 1
            )
        }
    }
}