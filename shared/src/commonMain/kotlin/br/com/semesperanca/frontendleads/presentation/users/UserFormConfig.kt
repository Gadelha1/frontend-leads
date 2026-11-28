package br.com.semesperanca.frontendleads.presentation.users

import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

private const val ROLE_KEY = "role"
private const val NAME_KEY = "name"
private const val EMAIL_KEY = "email"
private const val PASSWORD_KEY = "password"
private const val CRECI_KEY = "creci"
private const val BRANCH_OFFICE_KEY = "branchOfficeId"
private const val AGENCY_KEY = "realEstateAgencyId"
private const val PHONE_KEY = "phone"

fun userFormDefaults(): Map<String, String> = mapOf(
    ROLE_KEY to UserRole.REAL_ESTATE_AGENT.value,
    NAME_KEY to "",
    EMAIL_KEY to "",
    PASSWORD_KEY to "",
    CRECI_KEY to "",
    BRANCH_OFFICE_KEY to "",
    AGENCY_KEY to "",
    PHONE_KEY to "",
)

fun userFormRole(values: Map<String, String>): UserRole =
    UserRole.entries.firstOrNull { it.value == values[ROLE_KEY] } ?: UserRole.REAL_ESTATE_AGENT

fun userFormSections(
    role: UserRole,
    branchOffices: List<BranchOfficeDto>,
    agencies: List<RealEstateAgencyDto>,
): List<FormSection> {
    val roleOptions = UserRole.entries.map { FormOption(value = it.value, label = it.label) }
    val branchOptions = listOf(FormOption(value = "", label = "Nenhum")) +
        branchOffices.map { FormOption(value = it.id.orEmpty(), label = it.name ?: it.id.orEmpty()) }
    val agencyOptions = listOf(FormOption(value = "", label = "Nenhum")) +
        agencies.map { FormOption(value = it.id.orEmpty(), label = it.name ?: it.id.orEmpty()) }

    val common = FormSection(
        fields = listOf(
            FormField(
                key = ROLE_KEY,
                label = "Tipo de Usuário",
                type = FormFieldType.DROPDOWN,
                required = true,
                options = roleOptions,
            ),
            FormField(key = NAME_KEY, label = "Nome", required = true, maxLength = 100),
            FormField(key = EMAIL_KEY, label = "E-mail", required = true, maxLength = 120),
            FormField(
                key = PASSWORD_KEY,
                label = "Senha",
                type = FormFieldType.PASSWORD,
                required = true,
                maxLength = 60,
            ),
        ),
    )

    val conditional = when (role) {
        UserRole.REAL_ESTATE_AGENT -> FormSection(
            fields = listOf(
                FormField(key = CRECI_KEY, label = "CRECI", required = true, maxLength = 30),
                FormField(
                    key = BRANCH_OFFICE_KEY,
                    label = "Filial",
                    type = FormFieldType.DROPDOWN,
                    required = true,
                    options = branchOptions,
                ),
            ),
        )

        UserRole.MANAGER -> FormSection(
            fields = listOf(
                FormField(
                    key = BRANCH_OFFICE_KEY,
                    label = "Filial",
                    type = FormFieldType.DROPDOWN,
                    required = true,
                    options = branchOptions,
                ),
            ),
        )

        UserRole.BRANCH_OWNER -> FormSection(
            fields = listOf(
                FormField(
                    key = AGENCY_KEY,
                    label = "Agência",
                    type = FormFieldType.DROPDOWN,
                    required = true,
                    options = agencyOptions,
                ),
                FormField(key = PHONE_KEY, label = "Telefone (opcional)", maxLength = 20),
            ),
        )
    }

    return listOf(common, conditional)
}

fun validateUserForm(values: Map<String, String>): String? {
    val role = userFormRole(values)
    val password = values[PASSWORD_KEY].orEmpty()
    return when {
        values[NAME_KEY].isNullOrBlank() || values[EMAIL_KEY].isNullOrBlank() || password.isBlank() ->
            "Preencha nome, e-mail e senha"

        (role == UserRole.REAL_ESTATE_AGENT || role == UserRole.MANAGER) && password.length < 6 ->
            "Senha deve ter no mínimo 6 caracteres"

        role == UserRole.BRANCH_OWNER && password.length < 8 ->
            "Senha deve ter no mínimo 8 caracteres"

        role == UserRole.REAL_ESTATE_AGENT &&
            (values[CRECI_KEY].isNullOrBlank() || values[BRANCH_OFFICE_KEY].isNullOrBlank()) ->
            "Preencha CRECI e Filial"

        role == UserRole.MANAGER && values[BRANCH_OFFICE_KEY].isNullOrBlank() ->
            "Preencha Filial"

        role == UserRole.BRANCH_OWNER && values[AGENCY_KEY].isNullOrBlank() ->
            "Preencha Agência"

        else -> null
    }
}

fun toUser(values: Map<String, String>): UserUi =
    UserUi(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        role = userFormRole(values),
        creci = values[CRECI_KEY]?.trim()?.takeIf { it.isNotEmpty() },
        phone = values[PHONE_KEY]?.trim()?.takeIf { it.isNotEmpty() },
        branchOfficeId = values[BRANCH_OFFICE_KEY]?.trim()?.takeIf { it.isNotEmpty() },
        realEstateAgencyId = values[AGENCY_KEY]?.trim()?.takeIf { it.isNotEmpty() },
    )

fun toUserPassword(values: Map<String, String>): String = values[PASSWORD_KEY].orEmpty()
