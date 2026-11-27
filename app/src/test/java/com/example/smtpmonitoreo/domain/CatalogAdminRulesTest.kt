package com.example.smtpmonitoreo.domain

import com.example.smtpmonitoreo.data.model.RouteModel
import com.example.smtpmonitoreo.data.model.TransportUnit
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.data.model.UserRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogAdminRulesTest {

    private val r102 = RouteModel(
        id = "r102", lineNumber = "102", name = "Línea 102", origin = "Ceja El Alto",
        destination = "Sopocachi", tariffBs = 2.5, colorHex = "#00F0FF",
        stops = listOf("Ceja El Alto", "Pérez Velasco", "Sopocachi")
    )
    private val r231 = RouteModel(
        id = "r231", lineNumber = "231", name = "Línea 231",
        origin = "Periférica", destination = "Miraflores", tariffBs = 2.0
    )
    private val routes = listOf(r102, r231)
    private val unit = TransportUnit(plate = "4521-FGH", lineNumber = "102", isTransmitting = false)

    @Test
    fun el_borrador_no_repite_origen_ni_destino_en_las_paradas() {
        val draft = RouteEditing.draftOf(r102)

        assertEquals("Pérez Velasco", draft.stops)
        assertEquals("2.50", draft.tariff)
    }

    @Test
    fun editar_conserva_el_id_y_el_color_y_permite_quedarse_con_la_misma_linea() {
        val draft = RouteEditing.draftOf(r102).copy(name = "Línea 102 renovada")

        val route = (RouteEditing.validate(draft, r102, routes, emptyList()) as Validation.Ok).value

        assertEquals("r102", route.id)
        assertEquals("#00F0FF", route.colorHex)
        assertEquals("Línea 102 renovada", route.name)
    }

    @Test
    fun rechaza_una_linea_que_ya_usa_otra_ruta() {
        val draft = RouteEditing.draftOf(r102).copy(lineNumber = "231")

        assertEquals(
            Validation.Error("La línea 231 ya tiene una ruta oficial."),
            RouteEditing.validate(draft, r102, routes, emptyList())
        )
    }

    @Test
    fun no_cambia_el_numero_de_linea_si_tiene_unidades() {
        val draft = RouteEditing.draftOf(r102).copy(lineNumber = "105")

        assertTrue(RouteEditing.validate(draft, r102, routes, listOf(unit)) is Validation.Error)
        assertTrue(RouteEditing.validate(draft, r102, routes, emptyList()) is Validation.Ok)
    }

    @Test
    fun una_ruta_con_unidades_no_se_puede_eliminar() {
        assertNotNull(RouteEditing.deletionError(r102, listOf(unit)))
        assertNull(RouteEditing.deletionError(r231, listOf(unit)))
    }

    @Test
    fun una_unidad_en_ruta_o_asignada_a_un_chofer_no_se_puede_eliminar() {
        val chofer = UserAccount(
            uid = "c1", email = "c@smtp.bo", fullName = "Juan",
            role = UserRole.CHOFER, assignedVehicleId = "4521-FGH"
        )

        assertNotNull(UnitEditing.deletionError(unit.copy(isTransmitting = true), emptyList()))
        assertNotNull(UnitEditing.deletionError(unit, listOf(chofer)))
        assertNull(UnitEditing.deletionError(unit, emptyList()))
    }

    @Test
    fun editar_una_unidad_conserva_la_placa_y_exige_una_linea_oficial() {
        val draft = UnitEditing.draftOf(unit).copy(syndicate = "Sindicato Nuevo", driverName = " Luis ")

        val updated = (UnitEditing.validate(draft, unit, routes) as Validation.Ok).value

        assertEquals("4521-FGH", updated.plate)
        assertEquals("Luis", updated.driverName)
        assertEquals(
            Validation.Error("Selecciona una línea con ruta oficial."),
            UnitEditing.validate(draft.copy(lineNumber = "999"), unit, routes)
        )
    }
}