package com.example.smtpmonitoreo.data.demo

import com.example.smtpmonitoreo.domain.LaPazPlaces
import com.example.smtpmonitoreo.domain.RouteSearch
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoRoutesTest {

    private val routes = DemoRoutes.all.map { it.second }

    @Test
    fun cada_par_de_lugares_tiene_una_ruta_directa_en_ambos_sentidos() {
        for (origin in LaPazPlaces.names) {
            for (destination in LaPazPlaces.names) {
                if (origin == destination) continue
                assertNotNull(
                    "Sin ruta directa: $origin → $destination",
                    RouteSearch.find(routes, origin, destination)
                )
            }
        }
    }

    @Test
    fun cada_ruta_tiene_trazado_para_dibujarse_en_el_mapa() {
        routes.forEach { assertTrue("Línea ${it.lineNumber} sin trazado", it.waypoints.size >= 2) }
    }
}