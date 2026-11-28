package com.example.smtpmonitoreo.ui.dashboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.GpsOff
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.ui.components.ActionButton
import com.example.smtpmonitoreo.ui.components.ConnectionBanner
import com.example.smtpmonitoreo.ui.components.DashboardTopBar
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.FormError
import com.example.smtpmonitoreo.ui.components.LinePlate
import com.example.smtpmonitoreo.ui.components.SmtpMapView
import com.example.smtpmonitoreo.ui.components.routeColor
import com.example.smtpmonitoreo.ui.theme.BorderSubtle
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurface
import com.example.smtpmonitoreo.ui.theme.DarkSurfaceVariant
import com.example.smtpmonitoreo.ui.theme.Motion
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.SmtpNumeric
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary
import org.koin.compose.viewmodel.koinViewModel

private fun requiredPermissions(): Array<String> = buildList {
    add(Manifest.permission.ACCESS_FINE_LOCATION)
    add(Manifest.permission.ACCESS_COARSE_LOCATION)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        add(Manifest.permission.POST_NOTIFICATIONS)
    }
}.toTypedArray()

@Composable
fun ChoferDashboard(
    user: UserAccount,
    onLogout: () -> Unit,
    viewModel: ChoferViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // En reposo el estado es neutro (no es un error); transmitiendo pasa a verde
    val statusColor by animateColorAsState(
        targetValue = if (state.isTransmitting) StatusOk else TextSecondary,
        animationSpec = Motion.state(),
        label = "statusColor"
    )

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        if (result[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            viewModel.startTransmission()
        } else {
            viewModel.onPermissionDenied()
        }
    }

    val onToggle: () -> Unit = {
        val hasLocation = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        when {
            state.isTransmitting -> viewModel.stopTransmission()
            hasLocation -> viewModel.startTransmission()
            else -> permissionLauncher.launch(requiredPermissions())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        DashboardTopBar(
            user = user,
            role = UserRole.CHOFER,
            onLogout = onLogout
        )

        // Banner de Conectividad (RNF-18)
        ConnectionBanner()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // 1. Lo principal: ¿estoy transmitiendo?
            TransmisionCard(
                state = state,
                statusColor = statusColor,
                onToggle = onToggle
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Unidad asignada, en una línea
            UnidadAsignadaCard(state = state)

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Selector de optimización de batería y datos (RNF-23, RNF-24)
            SectionLabel("Ahorro de batería y datos móviles")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GpsMode.entries.forEach { mode ->
                    GpsModeChip(
                        label = "${mode.label} (${mode.seconds}s)",
                        sub = mode.sub,
                        isSelected = state.gpsMode == mode,
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.onGpsModeSelected(mode) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Telemetría
            SectionLabel("Posición en vivo")
            Spacer(modifier = Modifier.height(10.dp))

            SmtpMapView(
                units = state.units,
                routes = state.routes,
                selectedUnit = state.currentUnit,
                followSelected = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChoferStatCard(
                    title = "Velocidad",
                    value = "${state.currentUnit?.speedKmh?.toInt() ?: 0} km/h",
                    icon = Icons.Default.Speed,
                    modifier = Modifier.weight(1f)
                )
                ChoferStatCard(
                    title = "Intervalo GPS",
                    value = "${state.gpsMode.seconds} seg",
                    icon = Icons.Default.Timer,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// Control principal de GPS (RF-31, RF-32)
// Control principal de GPS (RF-31, RF-32)
@Composable
private fun TransmisionCard(
    state: ChoferUiState,
    statusColor: Color,
    onToggle: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = Motion.state()),
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, statusColor.copy(alpha = if (state.isTransmitting) 0.6f else 0.3f))
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                // El pulso solo existe mientras se transmite: al detenerse sale de la composición
                if (state.isTransmitting) TransmitPulse(color = statusColor)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.15f))
                        .border(2.dp, statusColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Crossfade(
                        targetState = state.isTransmitting,
                        animationSpec = Motion.state(),
                        label = "gpsIcon"
                    ) { transmitting ->
                        Icon(
                            imageVector = if (transmitting) Icons.Default.GpsFixed else Icons.Default.GpsOff,
                            contentDescription = null,   // el título de abajo ya dice el estado
                            tint = statusColor,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            AnimatedContent(
                targetState = state.isTransmitting,
                transitionSpec = { fadeIn(Motion.state()) togetherWith fadeOut(Motion.exit()) },
                label = "transmitText"
            ) { transmitting ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (transmitting) "Transmisión en vivo activa" else "Recorrido en pausa",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (transmitting) {
                            "Enviando ubicación GPS cada ${state.gpsMode.seconds} segundos al mapa de pasajeros"
                        } else {
                            "Presiona el botón para iniciar la emisión de GPS en tiempo real"
                        },
                        fontSize = 12.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            ActionButton(
                text = if (state.isTransmitting) "Finalizar recorrido GPS" else "Iniciar recorrido GPS en vivo",
                color = if (state.isTransmitting) StatusDanger else SignalPrimary,
                contentColor = DarkBackground,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
                onClick = onToggle
            )

            FormError(state.error)
        }
    }
}

/** Anillo que se expande y se desvanece: señal de que el GPS está emitiendo de verdad. */
@Composable
private fun TransmitPulse(color: Color) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val ringScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseScale"
    )
    val ringAlpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = ringScale
                scaleY = ringScale
                alpha = ringAlpha
            }
            .border(2.dp, color, CircleShape)
    )
}

// Unidad asignada por el administrador (RF-30)
@Composable
private fun UnidadAsignadaCard(state: ChoferUiState) {
    val unit = state.currentUnit
    val lineColor = unit
        ?.let { u -> state.routes.firstOrNull { it.lineNumber == u.lineNumber }?.colorHex }
        ?.let { routeColor(it) }
        ?: SignalPrimary

    FormCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (unit != null) {
                LinePlate(line = unit.lineNumber, color = lineColor)
            } else {
                Icon(
                    imageVector = Icons.Default.DirectionsBus,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tu unidad asignada",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
                Text(
                    text = when {
                        unit != null -> "${unit.vehicleType} ${unit.plate}"
                        state.assignedPlate != null -> state.assignedPlate
                        else -> "Sin unidad asignada"
                    },
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = when {
                        unit != null -> unit.syndicate
                        state.assignedPlate != null -> "La unidad no está registrada en el sistema"
                        else -> "Pide al administrador que te asigne una unidad para poder transmitir."
                    },
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GpsModeChip(
    label: String,
    sub: String,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val container by animateColorAsState(
        targetValue = if (isSelected) SignalPrimary.copy(alpha = 0.16f).compositeOver(DarkSurface) else DarkSurfaceVariant,
        animationSpec = Motion.state(),
        label = "chipContainer"
    )
    val border by animateColorAsState(
        targetValue = if (isSelected) SignalPrimary else BorderSubtle,
        animationSpec = Motion.state(),
        label = "chipBorder"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) SignalPrimary else TextPrimary,
        animationSpec = Motion.state(),
        label = "chipLabel"
    )

    Surface(
        modifier = modifier
            .heightIn(min = 56.dp)
            .clip(shape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        shape = shape,
        color = container,
        border = BorderStroke(1.dp, border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = sub,
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ChoferStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = DarkSurface,
        border = BorderStroke(1.dp, BorderSubtle.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,   // el título ya describe el indicador
                tint = TextSecondary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                fontFamily = SmtpNumeric,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Text(
                text = title,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        modifier = Modifier.semantics { heading() },
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextSecondary,
        letterSpacing = 0.4.sp
    )
}