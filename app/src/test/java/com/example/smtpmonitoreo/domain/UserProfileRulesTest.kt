package com.example.smtpmonitoreo.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserProfileRulesTest {

    @Test
    fun recorta_el_nombre_y_guarda_el_telefono_compacto() {
        val ok = (UserAdminRules.validateProfile(ProfileDraft(" Ana Mamani ", " +591 7123-4567 ")) as Validation.Ok).value

        assertEquals("Ana Mamani", ok.fullName)
        assertEquals("+59171234567", ok.phone)
    }

    @Test
    fun el_telefono_es_opcional() {
        val ok = (UserAdminRules.validateProfile(ProfileDraft("Ana", "")) as Validation.Ok).value

        assertEquals("", ok.phone)
    }

    @Test
    fun rechaza_nombre_vacio() {
        assertEquals(
            Validation.Error("Ingresa el nombre completo."),
            UserAdminRules.validateProfile(ProfileDraft(" ", "71234567"))
        )
    }

    @Test
    fun rechaza_telefonos_invalidos_y_nombres_demasiado_largos() {
        assertTrue(UserAdminRules.validateProfile(ProfileDraft("Ana", "12ab")) is Validation.Error)
        assertTrue(UserAdminRules.validateProfile(ProfileDraft("Ana", "123")) is Validation.Error)
        assertTrue(UserAdminRules.validateProfile(ProfileDraft("A".repeat(61), "")) is Validation.Error)
    }
}