package br.com.semesperanca.frontendleads.presentation.sensors

import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.presentation.ui.form.FormField
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import br.com.semesperanca.frontendleads.presentation.ui.form.FormOption
import br.com.semesperanca.frontendleads.presentation.ui.form.FormSection

/** O dispositivo vem da tela de sensores; o formulário edita o label e escolhe o imóvel. */
fun sensorAssociationSections(properties: List<PropertyDto>): List<FormSection> =
    listOf(
        FormSection(
            title = "Identificação",
            fields =
                listOf(
                    FormField(
                        key = "label",
                        label = "Nome do sensor",
                        type = FormFieldType.TEXT,
                        placeholder = "Ex.: Sensor da sala",
                        maxLength = 100,
                    ),
                ),
        ),
        FormSection(
            title = "Vínculo",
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

fun sensorAssociationDefaults(
    propertyId: String?,
    label: String? = null,
): Map<String, String> =
    buildMap {
        label?.takeIf { it.isNotBlank() }?.let { put("label", it) }
        propertyId?.takeIf { it.isNotBlank() }?.let { put("propertyId", it) }
    }
