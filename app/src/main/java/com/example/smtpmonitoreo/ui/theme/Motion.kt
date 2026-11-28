package com.example.smtpmonitoreo.ui.theme

import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween

/** Tokens de movimiento: tres duraciones y tres curvas. Cada animación debe reflejar un estado real. */
object Motion {
    const val FAST = 120       // feedback al presionar
    const val STANDARD = 200   // cambios de estado
    const val PANEL = 280      // entrada de paneles
    const val EXIT = 150       // las salidas nunca retrasan la tarea

    fun <T> press(): FiniteAnimationSpec<T> = tween(FAST, easing = FastOutSlowInEasing)
    fun <T> state(): FiniteAnimationSpec<T> = tween(STANDARD, easing = FastOutSlowInEasing)
    fun <T> enter(): FiniteAnimationSpec<T> = tween(PANEL, easing = LinearOutSlowInEasing)
    fun <T> exit(): FiniteAnimationSpec<T> = tween(EXIT, easing = FastOutLinearInEasing)
}