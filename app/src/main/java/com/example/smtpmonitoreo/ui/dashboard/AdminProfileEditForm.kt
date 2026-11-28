package com.example.smtpmonitoreo.ui.dashboard

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.smtpmonitoreo.data.model.UserAccount
import com.example.smtpmonitoreo.domain.ProfileDraft
import com.example.smtpmonitoreo.ui.components.AppTextField
import com.example.smtpmonitoreo.ui.components.FormCard
import com.example.smtpmonitoreo.ui.components.FormError
import com.example.smtpmonitoreo.ui.components.SectionLabel
import com.example.smtpmonitoreo.ui.theme.SignalPrimary
import com.example.smtpmonitoreo.ui.theme.TextPrimary
import com.example.smtpmonitoreo.ui.theme.TextSecondary

@Composable
internal fun ProfileEditForm(
    account: UserAccount,
    draft: ProfileDraft,
    error: String?,
    onChange: (ProfileDraft) -> Unit,
    onCancel: () -> Unit,
    onSave: () -> Unit
) {
    FormCard(
        modifier = Modifier.padding(vertical = 4.dp),
        borderColor = SignalPrimary.copy(alpha = 0.5f)
    ) {
        SectionLabel("Editando datos de la cuenta")
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = account.email,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        Text(
            text = "El correo no se puede cambiar: es el acceso de la cuenta y enlaza sus reportes.",
            fontSize = 12.sp,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(12.dp))

        AppTextField(
            value = draft.fullName,
            onValueChange = { onChange(draft.copy(fullName = it.take(60))) },
            label = "Nombre completo"
        )
        Spacer(modifier = Modifier.height(10.dp))
        AppTextField(
            value = draft.phone,
            onValueChange = { onChange(draft.copy(phone = it.take(15))) },
            label = "Teléfono (opcional)",
            keyboardType = KeyboardType.Phone
        )

        FormError(error)
        Spacer(modifier = Modifier.height(14.dp))
        EditButtons(onCancel = onCancel, onSave = onSave)
    }
}