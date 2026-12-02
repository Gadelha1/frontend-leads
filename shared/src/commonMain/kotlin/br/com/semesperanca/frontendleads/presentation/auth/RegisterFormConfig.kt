package br.com.semesperanca.frontendleads.presentation.auth

import br.com.semesperanca.frontendleads.data.dto.RegisterRequest
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

private const val NAME_KEY = "name"
private const val EMAIL_KEY = "email"
private const val PASSWORD_KEY = "password"
private const val CONFIRM_PASSWORD_KEY = "confirmPassword"

fun registerFormDefaults(): Map<String, String> =
    mapOf(
        NAME_KEY to "",
        EMAIL_KEY to "",
        PASSWORD_KEY to "",
        CONFIRM_PASSWORD_KEY to "",
    )

fun registerFormSections(): List<FormSection> =
    listOf(
        FormSection(
            title = "Dados de cadastro",
            fields =
                listOf(
                    FormField(
                        key = NAME_KEY,
                        label = "Nome",
                        required = true,
                        maxLength = 150,
                    ),
                    FormField(
                        key = EMAIL_KEY,
                        label = "E-mail",
                        required = true,
                        maxLength = 150,
                    ),
                    FormField(
                        key = PASSWORD_KEY,
                        label = "Senha",
                        type = FormFieldType.PASSWORD,
                        required = true,
                        maxLength = 60,
                    ),
                    FormField(
                        key = CONFIRM_PASSWORD_KEY,
                        label = "Confirmar senha",
                        type = FormFieldType.PASSWORD,
                        required = true,
                        maxLength = 60,
                    ),
                ),
        ),
    )

fun validateRegisterForm(values: Map<String, String>): String? {
    val name = values[NAME_KEY].orEmpty().trim()
    val email = values[EMAIL_KEY].orEmpty().trim()
    val password = values[PASSWORD_KEY].orEmpty()
    val confirmPassword = values[CONFIRM_PASSWORD_KEY].orEmpty()

    return when {
        name.isBlank() -> "Informe seu nome."
        email.isBlank() -> "Informe seu e-mail."
        !email.contains("@") -> "Informe um e-mail válido."
        password.isBlank() -> "Informe uma senha."
        password.length < 6 -> "A senha deve ter no mínimo 6 caracteres."
        confirmPassword.isBlank() -> "Confirme sua senha."
        password != confirmPassword -> "Senha e confirmação não coincidem."
        else -> null
    }
}

fun toRegisterRequest(values: Map<String, String>): RegisterRequest =
    RegisterRequest(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        password = values[PASSWORD_KEY].orEmpty(),
    )
