package com.example.smtpmonitoreo.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smtpmonitoreo.BuildConfig
import com.example.smtpmonitoreo.data.model.UserRole
import com.example.smtpmonitoreo.ui.components.BrandPlate
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.NoticeBanner
import com.example.smtpmonitoreo.ui.theme.*
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandPlate()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "SMTP Paceño",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Text(
            text = "Sistema de Monitoreo del Transporte Paceño",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(28.dp))

        FormCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = Motion.state()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (uiState.isResetMode) {
                    Text(
                        text = "Recuperar contraseña",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Escribe el correo de tu cuenta y te enviaremos un enlace para crear una contraseña nueva.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkSurfaceVariant)
                            .padding(4.dp)
                    ) {
                        TabButton(
                            text = "Iniciar sesión",
                            selected = !uiState.isRegisterMode,
                            modifier = Modifier.weight(1f),
                            onClick = { if (uiState.isRegisterMode) viewModel.toggleMode() }
                        )
                        TabButton(
                            text = "Registrarse",
                            selected = uiState.isRegisterMode,
                            modifier = Modifier.weight(1f),
                            onClick = { if (!uiState.isRegisterMode) viewModel.toggleMode() }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                AnimatedVisibility(
                    visible = uiState.isRegisterMode,
                    enter = fadeIn(Motion.enter()),
                    exit = fadeOut(Motion.exit())
                ) {
                    Column {
                        FuturisticTextField(
                            value = uiState.fullName,
                            onValueChange = viewModel::onFullNameChanged,
                            label = "Nombre completo",
                            leadingIcon = Icons.Default.Person
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                FuturisticTextField(
                    value = uiState.email,
                    onValueChange = viewModel::onEmailChanged,
                    label = "Correo electrónico",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )

                if (!uiState.isResetMode) {
                    Spacer(modifier = Modifier.height(12.dp))

                    FuturisticTextField(
                        value = uiState.password,
                        onValueChange = viewModel::onPasswordChanged,
                        label = "Contraseña",
                        leadingIcon = Icons.Default.Lock,
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onPasswordToggle = { passwordVisible = !passwordVisible }
                    )
                }

                if (!uiState.isRegisterMode && !uiState.isResetMode) {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                        TextButton(
                            onClick = viewModel::openReset,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("¿Olvidaste tu contraseña?", fontSize = 13.sp, color = SignalPrimary)
                        }
                    }
                }

                if (uiState.isRegisterMode) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Tu cuenta se crea como Pasajero. Las cuentas de Chofer, Alcaldía y " +
                                "Administrador las asigna un administrador.",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                uiState.errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(14.dp))
                    NoticeBanner(text = err, color = StatusDanger)
                }

                uiState.infoMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(14.dp))
                    NoticeBanner(text = msg, color = StatusOk)
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = viewModel::submit,
                    enabled = !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SignalPrimary,
                        contentColor = DarkBackground,
                        // Durante la carga el botón no debe "apagarse": se mantiene visible
                        disabledContainerColor = SignalPrimary.copy(alpha = 0.7f),
                        disabledContentColor = DarkBackground
                    )
                ) {
                    AnimatedContent(
                        targetState = uiState.isLoading,
                        transitionSpec = { fadeIn(Motion.press()) togetherWith fadeOut(Motion.press()) },
                        label = "submitContent"
                    ) { loading ->
                        if (loading) {
                            CircularProgressIndicator(
                                color = DarkBackground,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.5.dp
                            )
                        } else {
                            Text(
                                text = when {
                                    uiState.isResetMode -> "Enviar enlace de recuperación"
                                    uiState.isRegisterMode -> "Crear cuenta en el SMTP"
                                    else -> "Acceder al sistema"
                                },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                if (uiState.isResetMode) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = viewModel::closeReset,
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text("Volver a iniciar sesión", fontSize = 13.sp, color = TextSecondary)
                    }
                }
            }
        }

        // Acceso rápido: SOLO en builds de debug
        if (BuildConfig.DEMO_MODE) {
            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Modo demo (solo debug) · toca un rol para rellenar el correo",
                fontSize = 12.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))

            UserRole.entries.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { role ->
                        QuickRoleButton(
                            role = role,
                            icon = roleIcon(role),
                            modifier = Modifier.weight(1f),
                            onClick = { viewModel.prefillDemoAccount(role) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

private fun roleIcon(role: UserRole): ImageVector = when (role) {
    UserRole.PASAJERO -> Icons.Default.PersonPin
    UserRole.CHOFER -> Icons.Default.DirectionsBus
    UserRole.ALCALDIA -> Icons.Default.Shield
    UserRole.ADMINISTRADOR -> Icons.Default.AdminPanelSettings
}

@Composable
private fun TabButton(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) SignalPrimary.copy(alpha = 0.16f) else Color.Transparent)
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) SignalPrimary else TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FuturisticTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {}
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,   // la etiqueta del campo ya lo describe
                tint = TextSecondary,
                modifier = Modifier.size(20.dp)
            )
        },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = onPasswordToggle) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else null,
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DarkSurfaceVariant,
            unfocusedContainerColor = DarkSurfaceVariant,
            focusedBorderColor = SignalPrimary,
            unfocusedBorderColor = CyberBorder,
            focusedLabelColor = SignalPrimary,
            unfocusedLabelColor = TextSecondary,
            cursorColor = SignalPrimary,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun QuickRoleButton(
    role: UserRole,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(DarkSurfaceVariant)
            .border(1.dp, role.accentColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = role.accentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = role.displayName,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}