package com.example.smtpmonitoreo.domain

import com.example.smtpmonitoreo.data.model.RouteModel
import com.example.smtpmonitoreo.data.model.TransportUnit
import com.example.smtpmonitoreo.data.model.UserAccount
import java.util.Locale

object RouteEditing {

    fun draftOf(route: RouteModel): RouteDraft {
        val intermediate = route.stops.filterNot {
            it.equals(route.origin, ignoreCase = true) || it.equals(route.destination, ignoreCase = true)
        }
        return RouteDraft(
            lineNumber = route.lineNumber,
            name = route.name,
            origin = route.origin,
            destination = route.destination,
            tariff = String.format(Locale.US, "%.2f", route.tariffBs),
            stops = intermediate.joinToString(", ")
        )
    }

    fun validate(
        draft: RouteDraft,
        original: RouteModel,
        routes: List<RouteModel>,
        units: List<TransportUnit>
    ): Validation<RouteModel> {
        // La ruta que se edita no cuenta como "línea repetida"
        val parsed = when (val result = RouteRegistration.validate(draft, routes.filter { it.id != original.id })) {
            is Validation.Error -> return result
            is Validation.Ok -> result.value
        }
        val unitsOnLine = units.count { it.lineNumber == original.lineNumber }
        if (parsed.lineNumber != original.lineNumber && unitsOnLine > 0) {
            return Validation.Error(
                "No puedes cambiar el número de la línea ${original.lineNumber}: " +
                        "tiene $unitsOnLine unidad(es) registrada(s)."
            )
        }
        return Validation.Ok(parsed.copy(id = original.id, colorHex = original.colorHex))
    }

    fun deletionError(route: RouteModel, units: List<TransportUnit>): String? {
        val count = units.count { it.lineNumber == route.lineNumber }
        return if (count > 0) {
            "La línea ${route.lineNumber} tiene $count unidad(es) registrada(s). Elimínalas o reasígnalas antes."
        } else null
    }
}

object UnitEditing {

    fun draftOf(unit: TransportUnit) = UnitDraft(
        plate = unit.plate,
        lineNumber = unit.lineNumber,
        syndicate = unit.syndicate,
        vehicleType = unit.vehicleType,
        driverName = unit.driverName
    )

    /** La placa no cambia: es el ID del documento y la usa el chofer asignado. */
    fun validate(draft: UnitDraft, original: TransportUnit, routes: List<RouteModel>): Validation<TransportUnit> {
        if (routes.none { it.lineNumber == draft.lineNumber }) {
            return Validation.Error("Selecciona una línea con ruta oficial.")
        }
        if (draft.syndicate.isBlank()) return Validation.Error("Ingresa el sindicato o asociación.")
        if (draft.driverName.isBlank()) return Validation.Error("Ingresa el nombre del chofer.")

        return Validation.Ok(
            original.copy(
                lineNumber = draft.lineNumber,
                syndicate = draft.syndicate.trim(),
                vehicleType = draft.vehicleType,
                driverName = draft.driverName.trim()
            )
        )
    }

    fun deletionError(unit: TransportUnit, users: List<UserAccount>): String? {
        if (unit.isTransmitting) {
            return "La unidad ${unit.plate} está transmitiendo ahora. Espera a que finalice el recorrido."
        }
        val driver = users.firstOrNull { it.assignedVehicleId == unit.plate }
        if (driver != null) {
            val who = driver.fullName.ifBlank { driver.email }
            return "La unidad ${unit.plate} está asignada a $who. Quítasela en Cuentas y Roles primero."
        }
        return null
    }
}