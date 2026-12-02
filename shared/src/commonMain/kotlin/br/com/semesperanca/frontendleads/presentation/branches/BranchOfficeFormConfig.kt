package br.com.semesperanca.frontendleads.presentation.branches

import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOfficeRequestDto
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOfficeRequestDto
import br.com.semesperanca.frontendleads.domain.repository.UserSummary
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldWidth
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

fun branchOfficeFormSections(
    branchOwners: List<UserSummary>,
    isEditing: Boolean,
): List<FormSection> {
    val sections =
        mutableListOf(
            FormSection(
                title = "Dados da Filial",
                fields =
                    listOf(
                        FormField(key = "name", label = "Nome da Filial", required = true, maxLength = 150),
                        FormField(
                            key = "phone",
                            label = "Telefone",
                            maxLength = 20,
                            placeholder = "(11) 99999-9999",
                            width = FormFieldWidth.HALF,
                        ),
                        FormField(
                            key = "address",
                            label = "Endereço",
                            maxLength = 255,
                            placeholder = "Rua, número - bairro, cidade/UF",
                        ),
                    ),
            ),
        )

    if (!isEditing) {
        sections +=
            FormSection(
                title = "Vínculo",
                fields =
                    listOf(
                        FormField(
                            key = "branchOwnerId",
                            label = "Responsável (Branch Owner)",
                            type = FormFieldType.DROPDOWN,
                            required = true,
                            placeholder = "Selecione o responsável",
                            options =
                                branchOwners.mapNotNull { owner ->
                                    val id = owner.id.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                                    val name = owner.name.takeIf { it.isNotBlank() } ?: owner.email
                                    val email = owner.email.takeIf { it.isNotBlank() }
                                    FormOption(
                                        value = id,
                                        label = if (email == null) name else "$name — $email",
                                    )
                                },
                        ),
                    ),
            )
    }

    return sections
}

fun branchOfficeFormDefaults(office: BranchOfficeDto? = null): Map<String, String> =
    mapOf(
        "name" to (office?.name ?: ""),
        "phone" to (office?.phone ?: ""),
        "address" to (office?.address ?: ""),
        "branchOwnerId" to (office?.branchOwnerId ?: ""),
    )

fun toCreateBranchOfficeRequest(values: Map<String, String>): CreateBranchOfficeRequestDto {
    fun text(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    return CreateBranchOfficeRequestDto(
        name = text("name") ?: "",
        address = text("address"),
        phone = text("phone"),
        branchOwnerId = text("branchOwnerId") ?: "",
    )
}

fun toUpdateBranchOfficeRequest(values: Map<String, String>): UpdateBranchOfficeRequestDto {
    fun text(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    return UpdateBranchOfficeRequestDto(
        name = text("name") ?: "",
        address = text("address"),
        phone = text("phone"),
    )
}
