package br.com.semesperanca.frontendleads.presentation.leads

import br.com.semesperanca.frontendleads.data.dto.CreateLeadRequestDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgentDto
import br.com.semesperanca.frontendleads.data.dto.UpdateLeadRequestDto
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldWidth
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

private enum class TransactionType(val value: String, val label: String) {
    VENDA("VENDA", "Venda"),
    ALUGUEL("ALUGUEL", "Aluguel"),
}

private enum class LeadTemperature(val value: String, val label: String) {
    QUENTE("QUENTE", "Quente"),
    MORNA("MORNA", "Morna"),
    FRIA("FRIA", "Fria"),
}

fun leadFormSections(
    agents: List<RealEstateAgentDto> = emptyList(),
    isEditing: Boolean = false,
    hideAgentSelection: Boolean = false,
): List<FormSection> {
    val sections =
        mutableListOf(
            FormSection(
                title = "Dados do Lead",
                fields = listOf(
                    FormField(key = "name", label = "Nome", required = true, maxLength = 120),
                    FormField(key = "email", label = "E-mail", required = true),
                    FormField(
                        key = "phone",
                        label = "Telefone",
                        type = FormFieldType.INTEGER,
                        maxLength = 11,
                        width = FormFieldWidth.HALF,
                    ),
                    FormField(
                        key = "transactionType",
                        label = "Tipo de Transação",
                        type = FormFieldType.DROPDOWN,
                        width = FormFieldWidth.HALF,
                        options = TransactionType.entries.map { FormOption(value = it.value, label = it.label) },
                    ),
                    FormField(
                        key = "temperature",
                        label = "Temperatura",
                        type = FormFieldType.DROPDOWN,
                        width = FormFieldWidth.HALF,
                        options = LeadTemperature.entries.map { FormOption(value = it.value, label = it.label) },
                    ),
                    FormField(key = "leadOrigin", label = "Origem", width = FormFieldWidth.HALF),
                ),
            ),
            FormSection(
                title = "Mensagem",
                fields = listOf(
                    FormField(key = "message", label = "Mensagem", type = FormFieldType.MULTILINE),
                ),
            ),
        )

    if (!isEditing && !hideAgentSelection) {
        sections +=
            FormSection(
                title = "Vinculação",
                fields = listOf(
                    FormField(
                        key = "realEstateAgentId",
                        label = "Corretor",
                        type = FormFieldType.DROPDOWN,
                        required = true,
                        options =
                            agents.mapNotNull { agent ->
                                val id = agent.id?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                                val name = agent.name?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                                val creci = agent.creci?.takeIf { it.isNotBlank() }
                                FormOption(
                                    value = id,
                                    label = if (creci == null) name else "$name — CRECI $creci",
                                )
                            },
                    ),
                ),
            )
    }

    return sections
}

fun leadFormDefaults(
    lead: LeadUi? = null,
    currentAgentId: String? = null,
): Map<String, String> {
    val defaults =
        mapOf(
            "name" to "",
            "email" to "",
            "phone" to "",
            "transactionType" to "",
            "temperature" to "",
            "leadOrigin" to "",
            "message" to "",
            "realEstateAgentId" to currentAgentId.orEmpty(),
        )
    if (lead == null) return defaults

    val transactionType =
        when (lead.transactionType) {
            "SALE", "VENDA" -> "VENDA"
            "RENT", "ALUGUEL" -> "ALUGUEL"
            else -> ""
        }
    return defaults +
        mapOf(
            "name" to lead.name,
            "email" to lead.email,
            "phone" to lead.phone.filter { it.isDigit() },
            "transactionType" to transactionType,
            "temperature" to lead.temperature,
            "leadOrigin" to lead.leadOrigin,
            "message" to lead.message,
            "realEstateAgentId" to lead.realEstateAgentId,
        )
}

private data class LeadFormValues(
    val name: String,
    val email: String?,
    val phoneNumber: Long?,
    val message: String?,
    val temperature: String?,
    val transactionType: String?,
    val leadOrigin: String?,
    val realEstateAgentId: String?,
)

private fun readLeadFormValues(
    values: Map<String, String>,
    omitInvalidPhone: Boolean = false,
): LeadFormValues {
    fun text(key: String): String? = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    val digits = values["phone"]?.filter { it.isDigit() }?.takeIf { it.isNotEmpty() }
    val phoneNumber =
        digits
            ?.takeIf { !omitInvalidPhone || it.length in 8..20 }
            ?.toLongOrNull()
    return LeadFormValues(
        name = text("name") ?: "",
        email = text("email"),
        phoneNumber = phoneNumber,
        message = text("message"),
        temperature = text("temperature"),
        transactionType = text("transactionType"),
        leadOrigin = text("leadOrigin"),
        realEstateAgentId = text("realEstateAgentId"),
    )
}

fun toCreateLeadRequest(values: Map<String, String>): CreateLeadRequestDto {
    val form = readLeadFormValues(values)
    return CreateLeadRequestDto(
        realEstateAgentId = form.realEstateAgentId,
        name = form.name,
        email = form.email,
        phoneNumber = form.phoneNumber,
        message = form.message,
        temperature = form.temperature,
        transactionType = form.transactionType,
        leadOrigin = form.leadOrigin,
    )
}

fun toUpdateLeadRequest(values: Map<String, String>): UpdateLeadRequestDto {
    val form = readLeadFormValues(values, omitInvalidPhone = true)
    return UpdateLeadRequestDto(
        name = form.name,
        email = form.email,
        phoneNumber = form.phoneNumber?.toString(),
        message = form.message,
        temperature = form.temperature,
        transactionType = form.transactionType,
        source = null,
        status = null,
        realEstateAgentId = form.realEstateAgentId,
    )
}
