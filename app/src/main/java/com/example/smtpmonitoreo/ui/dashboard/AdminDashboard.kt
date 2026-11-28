package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.EditRoad
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storage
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smtpmonitoreo.data.model.AccountStatus
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.domain.ProfileDraft
import com.example.smtpmonitoreo.ui.components.AppTextField
import com.example.smtpmonitoreo.ui.components.ConnectionBanner
import com.example.smtpmonitoreo.ui.components.DashboardTopBar
import com.example.smtpmonitoreo.ui.components.DropdownSelector
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.NoticeBanner
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.components.StatusPill
import com.example.smtpmonitoreo.ui.theme.BorderSubtle
import com.example.smtpmonitoreo.ui.theme.DarkBackground
import com.example.smtpmonitoreo.ui.theme.DarkSurface
import com.example.smtpmonitoreo.ui.theme.DarkSurfaceVariant
import com.example.smtpmonitoreo.ui.theme.Motion
import com.example.smtpmonitoreo.ui.theme.RoleAdminColor
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.StatusDanger
import com.example.smtpmonitoreo.ui.theme.StatusOk
import com.example.smtpmonitoreo.ui.theme.TextMuted
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary
import com.example.smtpmonitoreo.ui.theme.accentColor
import org.koin.compose.viewmodel.koinViewModel

private const val NO_UNIT = "Sin unidad"

private data class AdminTabSpec(val tab: AdminTab, val label: String, val icon: ImageVector)

private val adminTabs = listOf(
    AdminTabSpec(AdminTab.CUENTAS, "Cuentas y roles", Icons.Default.People),
    AdminTabSpec(AdminTab.CATALOGO, "Rutas y unidades", Icons.Default.EditRoad),
    AdminTabSpec(AdminTab.SISTEMA, "Sistema y logs", Icons.Default.Storage)
)

@Composable
fun AdminDashboard(
    user: UserAccount,
    onLogout: () -> Unit,
    onSwitchRolePreview: (UserRole) -> Unit = {},
    viewModel: AdminViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        DashboardTopBar(
            user = user,
            role = UserRole.ADMINISTRADOR,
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
                label = "adminTab"
            ) { tab ->
                Column {
                    when (tab) {
                        AdminTab.CUENTAS -> CuentasTab(
                            state = state,
                            onSearchChanged = viewModel::onSearchChanged,
                            onChangeRole = viewModel::changeRole,
                            onToggleStatus = viewModel::toggleStatus,
                            onAssignVehicle = viewModel::assignVehicle,
                            onStartEditProfile = viewModel::startEditProfile,
                            onProfileDraftChanged = viewModel::onProfileDraftChanged,
                            onCancelEditProfile = viewModel::cancelEditProfile,
                            onSaveProfile = viewModel::saveProfile
                        )
                        AdminTab.CATALOGO -> CatalogoTab(state = state, viewModel = viewModel)

                        AdminTab.SISTEMA -> SistemaTab(
                            state = state,
                            onLogFilterSelected = viewModel::onLogFilterSelected,
                            onSwitchRolePreview = onSwitchRolePreview,
                            onSeedDemoData = viewModel::seedDemoData,
                            onTestError = viewModel::recordTestError,
                            onTestCrash = viewModel::forceTestCrash
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        AdminBottomBar(
            selected = state.tab,
            onSelect = viewModel::onTabSelected
        )
    }
}

/** Navegación principal abajo, al alcance del pulgar. El acento es el del rol Administrador. */
@Composable
private fun AdminBottomBar(
    selected: AdminTab,
    onSelect: (AdminTab) -> Unit
) {
    Column {
        HorizontalDivider(color = BorderSubtle)
        NavigationBar(
            containerColor = DarkSurface,
            tonalElevation = 0.dp
        ) {
            adminTabs.forEach { spec ->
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
                        selectedIconColor = RoleAdminColor,
                        selectedTextColor = RoleAdminColor,
                        indicatorColor = RoleAdminColor.copy(alpha = 0.16f),
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary
                    )
                )
            }
        }
    }
}

// ------------------------------------------------------------------
// TAB 1: CUENTAS, ROLES Y PERMISOS (RF-50, RF-51)
// ------------------------------------------------------------------
@Composable
private fun CuentasTab(
    state: AdminUiState,
    onSearchChanged: (String) -> Unit,
    onChangeRole: (UserAccount, UserRole) -> Unit,
    onToggleStatus: (UserAccount) -> Unit,
    onAssignVehicle: (UserAccount, String?) -> Unit,
    onStartEditProfile: (UserAccount) -> Unit,
    onProfileDraftChanged: (ProfileDraft) -> Unit,
    onCancelEditProfile: () -> Unit,
    onSaveProfile: () -> Unit
) {
    SectionLabel("Cuentas registradas y permisos (${state.users.size})")
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = "Las cuentas se crean cuando cada persona se registra en la app (siempre como Pasajero). " +
                "Desde aquí le asignas su rol, la unidad (si es chofer) o la suspendes.",
        fontSize = 12.sp,
        color = TextSecondary
    )
    Spacer(modifier = Modifier.height(12.dp))

    AppTextField(
        value = state.search,
        onValueChange = onSearchChanged,
        label = "Buscar por nombre o correo"
    )
    Spacer(modifier = Modifier.height(10.dp))

    if (state.visibleUsers.isEmpty()) {
        Text(
            text = "No hay cuentas que coincidan.",
            fontSize = 13.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }

    state.visibleUsers.forEach { account ->
        if (state.editingUserUid == account.uid) {
            ProfileEditForm(
                account = account,
                draft = state.profileDraft,
                error = state.profileError,
                onChange = onProfileDraftChanged,
                onCancel = onCancelEditProfile,
                onSave = onSaveProfile
            )
        } else {
            UserCard(
                account = account,
                isMe = state.currentEmail?.equals(account.email, ignoreCase = true) == true,
                unitPlates = state.unitPlates,
                onChangeRole = { role -> onChangeRole(account, role) },
                onToggleStatus = { onToggleStatus(account) },
                onAssignVehicle = { plate -> onAssignVehicle(account, plate) },
                onEditProfile = { onStartEditProfile(account) }
            )
        }
    }
}

@Composable
private fun UserCard(
    account: UserAccount,
    isMe: Boolean,
    unitPlates: List<String>,
    onChangeRole: (UserRole) -> Unit,
    onToggleStatus: () -> Unit,
    onAssignVehicle: (String?) -> Unit,
    onEditProfile: () -> Unit
) {
    val suspended = account.status == AccountStatus.SUSPENDIDO
    val initial = account.fullName.trim().firstOrNull() ?: account.email.firstOrNull()

    FormCard(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar: inicial del nombre, aro del color del rol (decorativo)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(account.role.accentColor.copy(alpha = 0.16f))
                    .border(1.5.dp, account.role.accentColor, CircleShape)
                    .clearAndSetSemantics { },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = initial?.uppercase() ?: "?",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = account.role.accentColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = account.fullName + if (isMe) " (tú)" else "",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (suspended) TextMuted else TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = account.email,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (account.phone.isNotBlank()) {
                    Text(text = "Tel: ${account.phone}", fontSize = 12.sp, color = TextSecondary)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(
                text = account.status.label,
                color = if (suspended) StatusDanger else StatusOk
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Rol: lista desplegable, para que cambiar un permiso sea una acción deliberada
        Text("Rol", fontSize = 12.sp, color = TextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        DropdownSelector(
            value = account.role.displayName,
            options = UserRole.entries.map { it.displayName },
            onSelect = { name ->
                UserRole.entries.firstOrNull { it.displayName == name }?.let(onChangeRole)
            }
        )

        // Solo los choferes tienen una unidad asignada
        if (account.role == UserRole.CHOFER) {
            Spacer(modifier = Modifier.height(10.dp))
            Text("Unidad asignada", fontSize = 12.sp, color = TextSecondary)
            Spacer(modifier = Modifier.height(6.dp))
            DropdownSelector(
                value = account.assignedVehicleId ?: NO_UNIT,
                options = listOf(NO_UNIT) + unitPlates,
                onSelect = { onAssignVehicle(it.takeUnless { v -> v == NO_UNIT }) }
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Row {
            TextButton(
                onClick = onEditProfile,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Editar datos", fontSize = 13.sp, color = SignalPrimary)
            }
            TextButton(
                onClick = onToggleStatus,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    text = if (suspended) "Reactivar cuenta" else "Suspender cuenta",
                    fontSize = 13.sp,
                    color = if (suspended) StatusOk else StatusDanger
                )
            }
        }
    }
}

// Versión anterior del chip de rol (9 sp): ya no se usa, se conserva sin cambios.
@Composable
private fun RoleChip(
    role: UserRole,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() },
        color = if (selected) role.accentColor.copy(alpha = 0.2f) else DarkSurfaceVariant,
        border = BorderStroke(1.dp, if (selected) role.accentColor else BorderSubtle)
    ) {
        Text(
            text = role.displayName,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) role.accentColor else TextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )
    }
}