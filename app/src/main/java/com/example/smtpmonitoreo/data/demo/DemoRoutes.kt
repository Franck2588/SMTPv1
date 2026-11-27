package com.example.smtpmonitoreo.data.demo

import com.example.smtpmonitoreo.data.model.RouteModel
import com.example.smtpmonitoreo.domain.LaPazPlaces

/** Rutas oficiales de ejemplo. Cubren todas las combinaciones de LaPazPlaces para "Buscar ruta". */
object DemoRoutes {

    private fun route(
        id: String,
        line: String,
        name: String,
        tariffBs: Double,
        colorHex: String,
        stops: List<String>
    ): Pair<String, RouteModel> = id to RouteModel(
        lineNumber = line,
        name = name,
        origin = stops.first(),
        destination = stops.last(),
        tariffBs = tariffBs,
        colorHex = colorHex,
        waypoints = LaPazPlaces.waypointsFor(stops.first(), stops.drop(1).dropLast(1), stops.last()),
        stops = stops
    )

    val all: List<Pair<String, RouteModel>> = listOf(
        route(
            "route_102", "102", "Línea 102: Ceja El Alto - Pérez Velasco - Sopocachi", 2.50, "#00F0FF",
            listOf(
                "Ceja El Alto", "San Pedro", "Pérez Velasco", "Plaza Murillo",
                "El Obelisco", "Plaza Estudiante", "Monoblock UMSA", "Sopocachi"
            )
        ),
        route(
            "route_231", "231", "Línea 231: Periférica - Pérez Velasco - Miraflores", 2.00, "#00FF9D",
            listOf(
                "Periférica", "Pérez Velasco", "Plaza Murillo",
                "Monoblock UMSA", "Hospital del Niño", "Miraflores"
            )
        ),
        route(
            "route_trufi45", "Trufi 45", "Trufi 45: Calacoto - San Pedro - Pérez Velasco", 3.50, "#B056FF",
            listOf(
                "Calacoto", "Calacoto Calle 8", "San Miguel", "Plaza Isabel La Católica",
                "Sopocachi", "San Pedro", "Pérez Velasco"
            )
        ),
        route(
            "route_305", "305", "Línea 305: Ceja El Alto - Monoblock UMSA - Calacoto", 3.00, "#FFB700",
            listOf(
                "Ceja El Alto", "Pérez Velasco", "Plaza Murillo", "Monoblock UMSA",
                "Sopocachi", "Plaza Isabel La Católica", "San Miguel", "Calacoto"
            )
        ),
        route(
            "route_240", "240", "Línea 240: Miraflores - Sopocachi - Calacoto", 3.00, "#FF5C8A",
            listOf(
                "Miraflores", "Monoblock UMSA", "Sopocachi",
                "Plaza Isabel La Católica", "San Miguel", "Calacoto"
            )
        ),
        route(
            "route_321", "321", "Línea 321: Ceja El Alto - Pérez Velasco - Miraflores", 2.50, "#FF9E00",
            listOf(
                "Ceja El Alto", "San Pedro", "Pérez Velasco", "Plaza Murillo",
                "Plaza Villarroel", "Miraflores"
            )
        )
    )
}