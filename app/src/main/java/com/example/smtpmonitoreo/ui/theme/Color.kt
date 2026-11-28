package com.example.smtpmonitoreo.ui.theme

import androidx.compose.ui.graphics.Color

// ── Superficies: modo oscuro "Altiplano noche" ──
val DarkBackground = Color(0xFF0C1116)
val DarkSurface = Color(0xFF151C24)
val DarkSurfaceVariant = Color(0xFF1E2832)
val DarkSurfaceElevated = Color(0xFF273340)
val CyberBorder = Color(0xFF2C3945)          // uso puntual: mapa y estados seleccionados

// ── Texto ──
val TextPrimary = Color(0xFFEEF2F6)
val TextSecondary = Color(0xFF9AA8B8)
val TextMuted = Color(0xFF7D8B9B)            // ≥ 4.5:1 sobre fondo y superficie

// ── Semánticos (el significado vive aquí; los roles quedan aparte) ──
val SignalPrimary = Color(0xFF4DA8F0)        // acción principal
val StatusOk = Color(0xFF4CC972)             // en ruta, resuelto, pagada
val StatusWarn = Color(0xFFF5B63D)           // en revisión, emitida
val StatusDanger = Color(0xFFEF5B6F)         // error, acción destructiva

// ── Acento por rol (solo avatar, etiqueta de rol y pestaña activa) ──
val RolePasajeroColor = Color(0xFF4DA8F0)
val RoleChoferColor = Color(0xFF2BC0B4)
val RoleAlcaldiaColor = Color(0xFF9B8CF5)
val RoleAdminColor = Color(0xFFD9A066)

// ── Alias temporales: se mantienen para que cada lote compile; se retiran al final ──
val CyberCyan = SignalPrimary
val CyberEmerald = StatusOk
val CyberAmber = StatusWarn
val CyberRose = StatusDanger
val CyberViolet = RoleAlcaldiaColor