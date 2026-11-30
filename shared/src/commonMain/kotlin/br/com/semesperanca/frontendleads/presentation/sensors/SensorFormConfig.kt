package br.com.semesperanca.frontendleads.presentation.sensors

import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

/** O dispositivo vem da tela de sensores; o formulário só escolhe o imóvel. */
fun sensorAssociationSections(properties: List<PropertyDto>): List<FormSection> =
    listOf(
        FormSection(
            fields =
                listOf(
                    FormField(
                        key = "propertyId",
                        label = "Imóvel",
                        type = FormFieldType.DROPDOWN,
                        required = true,
                        options =
                            properties.map { property ->
                                FormOption(value = property.id, label = property.title)
                            },
                    ),
                ),
        ),
    )

fun sensorAssociationDefaults(propertyId: String?): Map<String, String> =
    if (propertyId.isNullOrBlank()) {
        emptyMap()
    } else {
        mapOf("propertyId" to propertyId)
    }
