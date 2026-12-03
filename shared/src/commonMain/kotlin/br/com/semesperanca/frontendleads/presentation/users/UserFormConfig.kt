package br.com.semesperanca.frontendleads.presentation.users

import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.CreateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.CreateManagerRequest
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateManagerRequest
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

fun userFormDefaults(user: UserUi? = null): Map<String, String> =
    mapOf(
        ROLE_KEY to (user?.role?.value ?: UserRole.REAL_ESTATE_AGENT.value),
        NAME_KEY to user?.name.orEmpty(),
        EMAIL_KEY to user?.email.orEmpty(),
        PASSWORD_KEY to "",
        CRECI_KEY to user?.creci.orEmpty(),
        BRANCH_OFFICE_KEY to user?.branchOfficeId.orEmpty(),
        AGENCY_KEY to user?.realEstateAgencyId.orEmpty(),
        PHONE_KEY to user?.phone.orEmpty(),
    )

fun userFormRole(values: Map<String, String>): UserRole =
    UserRole.entries.firstOrNull { it.value == values[ROLE_KEY] } ?: UserRole.REAL_ESTATE_AGENT

fun userFormSections(
    role: UserRole,
    branchOffices: List<BranchOfficeDto>,
    agencies: List<RealEstateAgencyDto>,
    isEditing: Boolean = false,
): List<FormSection> {
    val roleOptions = UserRole.entries.map { FormOption(value = it.value, label = it.label) }
    val branchOptions = listOf(FormOption(value = "", label = "Nenhum")) +
        branchOffices.map { FormOption(value = it.id.orEmpty(), label = it.name ?: it.id.orEmpty()) }
    val agencyOptions = listOf(FormOption(value = "", label = "Nenhum")) +
        agencies.map { FormOption(value = it.id.orEmpty(), label = it.name ?: it.id.orEmpty()) }

    val commonFields = mutableListOf<FormField>()
    if (!isEditing) {
        commonFields +=
            FormField(
                key = ROLE_KEY,
                label = "Tipo de Usuário",
                type = FormFieldType.DROPDOWN,
                required = true,
                options = roleOptions,
            )
    }
    commonFields += FormField(key = NAME_KEY, label = "Nome", required = true, maxLength = 100)
    commonFields += FormField(key = EMAIL_KEY, label = "E-mail", required = true, maxLength = 120)
    if (!isEditing) {
        commonFields +=
            FormField(
                key = PASSWORD_KEY,
                label = "Senha",
                type = FormFieldType.PASSWORD,
                required = true,
                maxLength = 60,
            )
    }

    val conditionalFields = when (role) {
        UserRole.REAL_ESTATE_AGENT ->
            listOf(
                FormField(key = CRECI_KEY, label = "CRECI", required = true, maxLength = 30),
                FormField(
                    key = BRANCH_OFFICE_KEY,
                    label = "Filial",
                    type = FormFieldType.DROPDOWN,
                    required = true,
                    options = branchOptions,
                ),
            )

        UserRole.MANAGER ->
            listOf(
                FormField(
                    key = BRANCH_OFFICE_KEY,
                    label = "Filial",
                    type = FormFieldType.DROPDOWN,
                    required = true,
                    options = branchOptions,
                ),
            )

        UserRole.BRANCH_OWNER ->
            listOfNotNull(
                FormField(key = PHONE_KEY, label = "Telefone (opcional)", maxLength = 20),
                if (!isEditing) {
                    FormField(
                        key = AGENCY_KEY,
                        label = "Agência",
                        type = FormFieldType.DROPDOWN,
                        required = true,
                        options = agencyOptions,
                    )
                } else {
                    null
                },
            )
    }

    return listOf(FormSection(fields = commonFields), FormSection(fields = conditionalFields))
}

fun validateUserForm(values: Map<String, String>, isEditing: Boolean = false): String? {
    val role = userFormRole(values)
    val name = values[NAME_KEY].orEmpty().trim()
    val email = values[EMAIL_KEY].orEmpty().trim()
    val password = values[PASSWORD_KEY].orEmpty()

    return when {
        name.isBlank() -> "Preencha o nome"
        email.isBlank() -> "Preencha o e-mail"
        !email.contains("@") -> "Informe um e-mail válido"
        !isEditing && password.isBlank() -> "Preencha a senha"
        !isEditing && (role == UserRole.REAL_ESTATE_AGENT || role == UserRole.MANAGER) && password.length < 6 ->
            "Senha deve ter no mínimo 6 caracteres"

        !isEditing && role == UserRole.BRANCH_OWNER && password.length < 8 ->
            "Senha deve ter no mínimo 8 caracteres"

        role == UserRole.REAL_ESTATE_AGENT &&
            (values[CRECI_KEY].isNullOrBlank() || values[BRANCH_OFFICE_KEY].isNullOrBlank()) ->
            "Preencha CRECI e Filial"

        role == UserRole.MANAGER && values[BRANCH_OFFICE_KEY].isNullOrBlank() ->
            "Preencha Filial"

        !isEditing && role == UserRole.BRANCH_OWNER && values[AGENCY_KEY].isNullOrBlank() ->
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

fun toCreateAgentRequest(values: Map<String, String>): CreateAgentRequest =
    CreateAgentRequest(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        password = values[PASSWORD_KEY].orEmpty(),
        creci = values[CRECI_KEY].orEmpty().trim(),
        branchOfficeId = values[BRANCH_OFFICE_KEY].orEmpty().trim(),
    )

fun toCreateManagerRequest(values: Map<String, String>): CreateManagerRequest =
    CreateManagerRequest(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        password = values[PASSWORD_KEY].orEmpty(),
        branchOfficeId = values[BRANCH_OFFICE_KEY].orEmpty().trim(),
    )

fun toCreateBranchOwnerRequest(values: Map<String, String>): CreateBranchOwnerRequest =
    CreateBranchOwnerRequest(
        realEstateAgencyId = values[AGENCY_KEY].orEmpty().trim(),
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        password = values[PASSWORD_KEY].orEmpty(),
        phone = values[PHONE_KEY]?.trim()?.takeIf { it.isNotEmpty() },
    )

fun toUpdateAgentRequest(values: Map<String, String>): UpdateAgentRequest =
    UpdateAgentRequest(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        creci = values[CRECI_KEY].orEmpty().trim(),
        branchOfficeId = values[BRANCH_OFFICE_KEY].orEmpty().trim(),
    )

fun toUpdateManagerRequest(values: Map<String, String>): UpdateManagerRequest =
    UpdateManagerRequest(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY].orEmpty().trim(),
        branchOfficeId = values[BRANCH_OFFICE_KEY].orEmpty().trim(),
    )

fun toUpdateBranchOwnerRequest(values: Map<String, String>): UpdateBranchOwnerRequest =
    UpdateBranchOwnerRequest(
        name = values[NAME_KEY].orEmpty().trim(),
        email = values[EMAIL_KEY]?.trim()?.takeIf { it.isNotEmpty() },
        phone = values[PHONE_KEY]?.trim()?.takeIf { it.isNotEmpty() },
    )
