
package com.example.smtpmonitoreo.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.smtpmonitoreo.BuildConfig
import com.example.smtpmonitoreo.data.demo.DemoSeeder
import com.example.smtpmonitoreo.data.model.AccountStatus
import com.example.smtpmonitoreo.data.model.IncidentReport
import com.example.smtpmonitoreo.data.model.LogLevel
import com.example.smtpmonitoreo.data.model.RouteModel
import com.example.smtpmonitoreo.data.model.SystemLog
import com.example.smtpmonitoreo.data.model.TransportUnit
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.data.repository.AdminRepository
import com.example.smtpmonitoreo.data.repository.AuthRepository
import com.example.smtpmonitoreo.data.repository.MonitoringRepository
import com.example.smtpmonitoreo.domain.AppMonitor
import com.example.smtpmonitoreo.domain.HealthCalculator
import com.example.smtpmonitoreo.domain.ProfileDraft
import com.example.smtpmonitoreo.domain.RouteDraft
import com.example.smtpmonitoreo.domain.RouteEditing
import com.example.smtpmonitoreo.domain.SystemHealth
import com.example.smtpmonitoreo.domain.UnitDraft
import com.example.smtpmonitoreo.domain.UnitEditing
import com.example.smtpmonitoreo.domain.UserAdminRules
import com.example.smtpmonitoreo.domain.Validation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_VISIBLE_LOGS = 50

enum class AdminTab { CUENTAS, CATALOGO, SISTEMA }


data class AdminUiState(
    val tab: AdminTab = AdminTab.CUENTAS,
    val notice: Notice? = null,

    // Datos en vivo
    val users: List<UserAccount> = emptyList(),
    val logs: List<SystemLog> = emptyList(),
    val health: SystemHealth = SystemHealth(),
    val currentEmail: String? = null,
    val unitPlates: List<String> = emptyList(),
    val routes: List<RouteModel> = emptyList(),
    val units: List<TransportUnit> = emptyList(),

    // Cuentas (RF-50, RF-51)
    val search: String = "",
    val editingUserUid: String? = null,
    val profileDraft: ProfileDraft = ProfileDraft(),
    val profileError: String? = null,
    // Rutas y unidades (editar / eliminar)
    val editingRoute: RouteModel? = null,
    val routeDraft: RouteDraft = RouteDraft(),
    val routeError: String? = null,
    val deletingRoute: RouteModel? = null,
    val editingUnit: TransportUnit? = null,
    val unitDraft: UnitDraft = UnitDraft(),
    val unitError: String? = null,
    val deletingUnit: TransportUnit? = null,
    // Sistema y logs
    val logFilter: LogLevel? = null
) {
    val visibleUsers: List<UserAccount>
        get() = users
            .filter {
                search.isBlank() ||
                        it.fullName.contains(search, ignoreCase = true) ||
                        it.email.contains(search, ignoreCase = true)
            }
            .sortedBy { it.fullName.lowercase() }

    val visibleLogs: List<SystemLog>
        get() = logs.filter { logFilter == null || it.level == logFilter }.take(MAX_VISIBLE_LOGS)
}

private data class AdminSnapshot(
    val users: List<UserAccount>,
    val logs: List<SystemLog>,
    val units: List<TransportUnit>,
    val incidents: List<IncidentReport>,
    val currentEmail: String?
)

class AdminViewModel(
    private val admin: AdminRepository,
    private val monitoring: MonitoringRepository,
    private val auth: AuthRepository,
    private val seeder: DemoSeeder,
    private val monitor: AppMonitor
) : ViewModel() {

    private val _state = MutableStateFlow(AdminUiState())
    val uiState: StateFlow<AdminUiState> = _state.asStateFlow()

    init {
        combine(
            admin.usersFlow,
            admin.logsFlow,
            monitoring.activeUnitsFlow,
            monitoring.incidentsFlow,
            auth.currentUserFlow
        ) { users, logs, units, incidents, me ->
            AdminSnapshot(users, logs, units, incidents, me?.email)
        }.onEach { snap ->
            _state.update {
                it.copy(
                    users = snap.users,
                    logs = snap.logs,
                    currentEmail = snap.currentEmail,
                    unitPlates = snap.units.map { it.plate }.sorted(),
                    units = snap.units,
                    health = HealthCalculator.compute(snap.users, snap.units, snap.incidents, snap.logs)
                )
            }
        }.launchIn(viewModelScope)
        monitoring.routesFlow
            .onEach { routes -> _state.update { it.copy(routes = routes) } }
            .launchIn(viewModelScope)
    }

    // ---------- Navegación ----------

    fun onTabSelected(tab: AdminTab) =
        _state.update { it.copy(tab = tab, notice = null) }

    // ---------- Cuentas ----------

    fun onSearchChanged(query: String) =
        _state.update { it.copy(search = query) }

    fun changeRole(target: UserAccount, newRole: UserRole) {
        if (target.role == newRole) return
        val s = _state.value

        val error = UserAdminRules.roleChangeError(s.users, target, newRole, s.currentEmail)
        if (error != null) {
            showNotice(error, isError = true)
            return
        }

        viewModelScope.launch {
            admin.updateUserRole(target.uid, newRole)
                .onSuccess {
                    audit("cambió el rol de ${target.email}: ${target.role.displayName} → ${newRole.displayName}")
                    showNotice("Rol de ${target.fullName} actualizado a ${newRole.displayName}.")
                }
                .onFailure { e ->
                    showNotice(e.localizedMessage ?: "No se pudo cambiar el rol.", isError = true)
                }
        }
    }

    fun toggleStatus(target: UserAccount) {
        val s = _state.value
        val newStatus = if (target.status == AccountStatus.ACTIVO) AccountStatus.SUSPENDIDO else AccountStatus.ACTIVO

        val error = UserAdminRules.suspensionError(s.users, target, s.currentEmail)
        if (error != null) {
            showNotice(error, isError = true)
            return
        }

        viewModelScope.launch {
            admin.updateUserStatus(target.uid, newStatus)
                .onSuccess {
                    audit("${if (newStatus == AccountStatus.SUSPENDIDO) "suspendió" else "reactivó"} la cuenta ${target.email}")
                    showNotice("Cuenta de ${target.fullName}: ${newStatus.label.lowercase()}.")
                }
                .onFailure { e ->
                    showNotice(e.localizedMessage ?: "No se pudo actualizar la cuenta.", isError = true)
                }
        }
    }

    fun assignVehicle(target: UserAccount, plate: String?) {
        if (target.role != UserRole.CHOFER || target.assignedVehicleId == plate) return

        viewModelScope.launch {
            admin.assignVehicle(target.uid, plate)
                .onSuccess {
                    audit(
                        if (plate == null) "quitó la unidad asignada a ${target.email}"
                        else "asignó la unidad $plate a ${target.email}"
                    )
                    showNotice(
                        if (plate == null) "Unidad desasignada de ${target.fullName}."
                        else "Unidad $plate asignada a ${target.fullName}."
                    )
                }
                .onFailure { e ->
                    showNotice(e.localizedMessage ?: "No se pudo asignar la unidad.", isError = true)
                }
        }
    }
    // ---------- Editar datos de la cuenta (nombre y teléfono) ----------

    fun startEditProfile(account: UserAccount) = _state.update {
        it.copy(
            editingUserUid = account.uid,
            profileDraft = ProfileDraft(account.fullName, account.phone),
            profileError = null,
            notice = null
        )
    }

    fun onProfileDraftChanged(draft: ProfileDraft) =
        _state.update { it.copy(profileDraft = draft, profileError = null) }

    fun cancelEditProfile() =
        _state.update { it.copy(editingUserUid = null, profileError = null) }

    fun saveProfile() {
        val s = _state.value
        val target = s.users.firstOrNull { it.uid == s.editingUserUid } ?: return

        when (val result = UserAdminRules.validateProfile(s.profileDraft)) {
            is Validation.Error -> _state.update { it.copy(profileError = result.message) }
            is Validation.Ok -> {
                val data = result.value
                val changed = buildList {
                    if (data.fullName != target.fullName) add("nombre")
                    if (data.phone != target.phone) add("teléfono")
                }
                if (changed.isEmpty()) {
                    cancelEditProfile()
                    return
                }

                viewModelScope.launch {
                    admin.updateUserProfile(target.uid, data.fullName, data.phone)
                        .onSuccess {
                            // Auditoría: qué campos cambiaron, nunca el valor (el teléfono es dato personal)
                            audit("modificó ${changed.joinToString(" y ")} de ${target.email}")
                            // Si el admin se edita a sí mismo, se refresca su barra superior
                            if (target.email.equals(s.currentEmail, ignoreCase = true)) auth.refreshProfile()
                            _state.update { it.copy(editingUserUid = null, profileError = null) }
                            showNotice("Datos de ${data.fullName} actualizados.")
                        }
                        .onFailure { e ->
                            _state.update {
                                it.copy(profileError = e.localizedMessage ?: "No se pudieron guardar los datos.")
                            }
                        }
                }
            }
        }
    }

    // ---------- Rutas: editar y eliminar ----------

    fun startEditRoute(route: RouteModel) = _state.update {
        it.copy(editingRoute = route, routeDraft = RouteEditing.draftOf(route), routeError = null, notice = null)
    }

    fun onRouteDraftChanged(draft: RouteDraft) =
        _state.update { it.copy(routeDraft = draft, routeError = null) }

    fun cancelEditRoute() =
        _state.update { it.copy(editingRoute = null, routeError = null) }

    fun saveRoute() {
        val s = _state.value
        val original = s.editingRoute ?: return
        when (val result = RouteEditing.validate(s.routeDraft, original, s.routes, s.units)) {
            is Validation.Error -> _state.update { it.copy(routeError = result.message) }
            is Validation.Ok -> viewModelScope.launch {
                monitoring.updateRoute(result.value)
                    .onSuccess {
                        audit("modificó la ruta ${original.lineNumber}")
                        _state.update { it.copy(editingRoute = null, routeError = null) }
                        showNotice("Ruta ${result.value.lineNumber} actualizada.")
                    }
                    .onFailure { e ->
                        _state.update { it.copy(routeError = e.localizedMessage ?: "No se pudo guardar la ruta.") }
                    }
            }
        }
    }

    fun askDeleteRoute(route: RouteModel) {
        val error = RouteEditing.deletionError(route, _state.value.units)
        if (error != null) showNotice(error, isError = true)
        else _state.update { it.copy(deletingRoute = route, notice = null) }
    }

    fun dismissDeleteRoute() = _state.update { it.copy(deletingRoute = null) }

    fun confirmDeleteRoute() {
        val route = _state.value.deletingRoute ?: return
        _state.update { it.copy(deletingRoute = null) }
        viewModelScope.launch {
            monitoring.deleteRoute(route.id)
                .onSuccess {
                    audit("eliminó la ruta ${route.lineNumber} (${route.origin} → ${route.destination})")
                    showNotice("Ruta ${route.lineNumber} eliminada.")
                }
                .onFailure { e ->
                    showNotice(e.localizedMessage ?: "No se pudo eliminar la ruta.", isError = true)
                }
        }
    }

    // ---------- Unidades: editar y eliminar ----------

    fun startEditUnit(unit: TransportUnit) = _state.update {
        it.copy(editingUnit = unit, unitDraft = UnitEditing.draftOf(unit), unitError = null, notice = null)
    }

    fun onUnitDraftChanged(draft: UnitDraft) =
        _state.update { it.copy(unitDraft = draft, unitError = null) }

    fun cancelEditUnit() =
        _state.update { it.copy(editingUnit = null, unitError = null) }

    fun saveUnit() {
        val s = _state.value
        val original = s.editingUnit ?: return
        when (val result = UnitEditing.validate(s.unitDraft, original, s.routes)) {
            is Validation.Error -> _state.update { it.copy(unitError = result.message) }
            is Validation.Ok -> viewModelScope.launch {
                monitoring.updateUnitDetails(result.value)
                    .onSuccess {
                        audit("modificó la unidad ${original.plate}")
                        _state.update { it.copy(editingUnit = null, unitError = null) }
                        showNotice("Unidad ${original.plate} actualizada.")
                    }
                    .onFailure { e ->
                        _state.update { it.copy(unitError = e.localizedMessage ?: "No se pudo guardar la unidad.") }
                    }
            }
        }
    }

    fun askDeleteUnit(unit: TransportUnit) {
        val error = UnitEditing.deletionError(unit, _state.value.users)
        if (error != null) showNotice(error, isError = true)
        else _state.update { it.copy(deletingUnit = unit, notice = null) }
    }

    fun dismissDeleteUnit() = _state.update { it.copy(deletingUnit = null) }

    fun confirmDeleteUnit() {
        val unit = _state.value.deletingUnit ?: return
        _state.update { it.copy(deletingUnit = null) }
        viewModelScope.launch {
            monitoring.deleteUnit(unit.plate)
                .onSuccess {
                    audit("eliminó la unidad ${unit.plate} (línea ${unit.lineNumber})")
                    showNotice("Unidad ${unit.plate} eliminada.")
                }
                .onFailure { e ->
                    showNotice(e.localizedMessage ?: "No se pudo eliminar la unidad.", isError = true)
                }
        }
    }

    // ---------- Sistema y logs ----------

    fun onLogFilterSelected(level: LogLevel?) =
        _state.update { it.copy(logFilter = level) }

    /** Solo debug: carga rutas, unidades, reportes e infracciones de ejemplo en Firestore. */
    fun seedDemoData() {
        viewModelScope.launch {
            seeder.seed()
                .onSuccess {
                    audit("cargó los datos de ejemplo")
                    showNotice("Datos de ejemplo cargados en Firestore.")
                }
                .onFailure { e ->
                    showNotice(e.localizedMessage ?: "No se pudieron cargar los datos de ejemplo.", isError = true)
                }
        }
    }
    /** Solo debug: registra un error no fatal para comprobar Crashlytics. */
    fun recordTestError() {
        if (!BuildConfig.DEMO_MODE) return
        monitor.recordError(RuntimeException("Error no fatal de prueba (SMTP)"), "PRUEBA")
        showNotice("Error de prueba registrado. Aparecerá en Crashlytics al reabrir la app.")
    }

    /** Solo debug: cierra la app a propósito para comprobar Crashlytics. */
    fun forceTestCrash() {
        if (!BuildConfig.DEMO_MODE) return
        throw RuntimeException("Cierre forzado de prueba (SMTP)")
    }

    // ---------- Utilidades ----------

    private suspend fun audit(message: String) {
        val actor = _state.value.currentEmail ?: "admin"
        admin.appendLog(LogLevel.INFO, "ADMIN", "$actor $message")
    }

    private fun showNotice(text: String, isError: Boolean = false) =
        _state.update { it.copy(notice = Notice(text, isError)) }
}
