package br.com.semesperanca.frontendleads.presentation.users

import br.com.semesperanca.frontendleads.data.dto.ChangePasswordRequest
import br.com.semesperanca.frontendleads.data.dto.ResetPasswordRequest
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

private const val CURRENT_PASSWORD_KEY = "currentPassword"
private const val NEW_PASSWORD_KEY = "newPassword"
private const val CONFIRM_PASSWORD_KEY = "confirmPassword"

fun passwordFormDefaults(): Map<String, String> =
    mapOf(
        CURRENT_PASSWORD_KEY to "",
        NEW_PASSWORD_KEY to "",
        CONFIRM_PASSWORD_KEY to "",
    )

fun passwordFormSections(isReset: Boolean): List<FormSection> {
    val fields = mutableListOf<FormField>()
    if (!isReset) {
        fields +=
            FormField(
                key = CURRENT_PASSWORD_KEY,
                label = "Senha atual",
                type = FormFieldType.PASSWORD,
                required = true,
                maxLength = 60,
            )
    }
    fields +=
        FormField(
            key = NEW_PASSWORD_KEY,
            label = "Nova senha",
            type = FormFieldType.PASSWORD,
            required = true,
            maxLength = 60,
        )
    fields +=
        FormField(
            key = CONFIRM_PASSWORD_KEY,
            label = "Confirmar nova senha",
            type = FormFieldType.PASSWORD,
            required = true,
            maxLength = 60,
        )
    return listOf(FormSection(fields = fields))
}

fun validatePasswordForm(values: Map<String, String>, isReset: Boolean): String? {
    val currentPassword = values[CURRENT_PASSWORD_KEY].orEmpty()
    val newPassword = values[NEW_PASSWORD_KEY].orEmpty()
    val confirmPassword = values[CONFIRM_PASSWORD_KEY].orEmpty()

    return when {
        !isReset && currentPassword.isBlank() -> "Informe a senha atual"
        newPassword.isBlank() -> "Informe a nova senha"
        newPassword.length < 6 -> "A nova senha deve ter no mínimo 6 caracteres"
        confirmPassword.isBlank() -> "Confirme a nova senha"
        newPassword != confirmPassword -> "Senha e confirmação não coincidem"
        else -> null
    }
}

fun toChangePasswordRequest(values: Map<String, String>): ChangePasswordRequest =
    ChangePasswordRequest(
        currentPassword = values[CURRENT_PASSWORD_KEY].orEmpty(),
        newPassword = values[NEW_PASSWORD_KEY].orEmpty(),
        confirmPassword = values[CONFIRM_PASSWORD_KEY].orEmpty(),
    )

fun toResetPasswordRequest(values: Map<String, String>): ResetPasswordRequest =
    ResetPasswordRequest(
        newPassword = values[NEW_PASSWORD_KEY].orEmpty(),
        confirmPassword = values[CONFIRM_PASSWORD_KEY].orEmpty(),
    )
