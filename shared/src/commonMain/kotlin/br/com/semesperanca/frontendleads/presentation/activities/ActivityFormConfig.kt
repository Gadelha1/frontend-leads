package br.com.semesperanca.frontendleads.presentation.activities

import br.com.semesperanca.frontendleads.data.dto.ActivityDto
import br.com.semesperanca.frontendleads.data.dto.CreateActivityRequestDto
import br.com.semesperanca.frontendleads.data.dto.LeadDto
import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateActivityRequestDto
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldWidth
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

enum class ActivityCompleted(val value: String, val label: String) {
    PENDING("false", "Pendente"),
    DONE("true", "Concluída"),
}

fun activityFormSections(leads: List<LeadDto>, properties: List<PropertyDto>): List<FormSection> = listOf(
    FormSection(
        fields = listOf(
            FormField(
                key = "leadId",
                label = "Lead",
                required = true,
                type = FormFieldType.DROPDOWN,
                options = leads.map { FormOption(value = it.id ?: "", label = it.name ?: it.email ?: "Sem nome") },
            ),
            FormField(
                key = "propertyId",
                label = "Imóvel (opcional)",
                type = FormFieldType.DROPDOWN,
                options = listOf(FormOption(value = "", label = "Nenhum")) + 
                    properties.map { FormOption(value = it.id, label = it.title) },
            ),
            FormField(key = "title", label = "Título", required = true, maxLength = 150),
            FormField(key = "description", label = "Descrição", required = true, type = FormFieldType.MULTILINE),
            FormField(
                key = "activityDate",
                label = "Data e Hora (yyyy-MM-ddTHH:mm)",
                required = true,
                placeholder = "2026-10-15T14:30",
            ),
            FormField(
                key = "completed",
                label = "Status",
                type = FormFieldType.DROPDOWN,
                width = FormFieldWidth.HALF,
                options = ActivityCompleted.entries.map { FormOption(value = it.value, label = it.label) },
            ),
        ),
    ),
)

fun activityFormFields(leads: List<LeadDto>, properties: List<PropertyDto>): List<FormField> = 
    activityFormSections(leads, properties).flatMap { it.fields }

fun activityFormDefaults(activity: ActivityDto? = null): Map<String, String> = mapOf(
    "leadId" to (activity?.leadId ?: ""),
    "propertyId" to (activity?.propertyId ?: ""),
    "title" to (activity?.title ?: ""),
    "description" to (activity?.description ?: ""),
    "activityDate" to (activity?.activityDate?.take(16) ?: ""),
    "completed" to (activity?.completed?.toString() ?: "false"),
)

fun toCreateActivityRequest(values: Map<String, String>): CreateActivityRequestDto {
    fun text(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    return CreateActivityRequestDto(
        leadId = text("leadId") ?: "",
        propertyId = text("propertyId"),
        title = text("title") ?: "",
        description = text("description") ?: "",
        activityDate = text("activityDate") ?: "",
    )
}

fun toUpdateActivityRequest(values: Map<String, String>): UpdateActivityRequestDto {
    fun text(key: String) = values[key]?.trim()?.takeIf { it.isNotEmpty() }
    return UpdateActivityRequestDto(
        propertyId = text("propertyId"),
        title = text("title") ?: "",
        description = text("description") ?: "",
        activityDate = text("activityDate") ?: "",
        completed = values["completed"]?.toBooleanStrictOrNull() ?: false,
    )
}
