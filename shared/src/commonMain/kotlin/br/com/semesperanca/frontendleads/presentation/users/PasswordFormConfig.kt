package br.com.semesperanca.frontendleads.presentation.users

import br.com.semesperanca.frontendleads.data.dto.ChangePasswordRequest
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

fun passwordFormSections(isReset: Boolean): List<FormSection> =
    listOf(
        FormSection(
            fields =
                listOfNotNull(
                    if (!isReset) {
                        FormField(
                            key = CURRENT_PASSWORD_KEY,
                            label = "Senha atual",
                            type = FormFieldType.PASSWORD,
                            required = true,
                            maxLength = 60,
                        )
                    } else {
                        null
                    },
                    FormField(
                        key = NEW_PASSWORD_KEY,
                        label = "Nova senha",
                        type = FormFieldType.PASSWORD,
                        required = true,
                        maxLength = 60,
                    ),
                    FormField(
                        key = CONFIRM_PASSWORD_KEY,
                        label = "Confirmar nova senha",
                        type = FormFieldType.PASSWORD,
                        required = true,
                        maxLength = 60,
                    ),
                ),
        ),
    )

fun validatePasswordForm(values: Map<String, String>, isReset: Boolean): String? {
    val current = values[CURRENT_PASSWORD_KEY].orEmpty()
    val new = values[NEW_PASSWORD_KEY].orEmpty()
    val confirm = values[CONFIRM_PASSWORD_KEY].orEmpty()
    return when {
        !isReset && current.isBlank() -> "Preencha a senha atual"
        new.isBlank() -> "Preencha a nova senha"
        confirm.isBlank() -> "Confirme a nova senha"
        new.length < 6 -> "Nova senha deve ter no mínimo 6 caracteres"
        new != confirm -> "As senhas não coincidem"
        else -> null
    }
}

fun toChangePasswordRequest(values: Map<String, String>): ChangePasswordRequest =
    ChangePasswordRequest(
        currentPassword = values[CURRENT_PASSWORD_KEY].orEmpty(),
        newPassword = values[NEW_PASSWORD_KEY].orEmpty(),
        confirmPassword = values[CONFIRM_PASSWORD_KEY].orEmpty(),
    )
