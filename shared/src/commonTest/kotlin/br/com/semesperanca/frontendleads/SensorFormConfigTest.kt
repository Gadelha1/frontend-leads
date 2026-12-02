package br.com.semesperanca.frontendleads

import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.presentation.sensors.sensorAssociationDefaults
import br.com.semesperanca.frontendleads.presentation.sensors.sensorAssociationSections
import br.com.semesperanca.frontendleads.presentation.ui.form.FormFieldType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SensorFormConfigTest {

    private val property =
        PropertyDto(
            id = "prop-1",
            realEstateAgencyId = "agency-1",
            title = "Apartamento Centro",
        )

    @Test
    fun associationFormHasLabelAndPropertyFields() {
        val fields = sensorAssociationSections(listOf(property)).flatMap { it.fields }

        assertEquals(2, fields.size)

        val label = fields.first { it.key == "label" }
        assertEquals(FormFieldType.TEXT, label.type)
        assertEquals(100, label.maxLength)

        val propertyField = fields.first { it.key == "propertyId" }
        assertEquals(FormFieldType.DROPDOWN, propertyField.type)
        assertTrue(propertyField.required)
        assertEquals("prop-1", propertyField.options.single().value)
        assertEquals("Apartamento Centro", propertyField.options.single().label)
    }

    @Test
    fun defaultsPreFillBoundPropertyAndLabel() {
        assertEquals(mapOf("propertyId" to "prop-1"), sensorAssociationDefaults("prop-1"))
        assertEquals(
            mapOf("label" to "Sensor da sala", "propertyId" to "prop-1"),
            sensorAssociationDefaults("prop-1", "Sensor da sala"),
        )
        assertEquals(mapOf("label" to "Sensor da sala"), sensorAssociationDefaults(null, "Sensor da sala"))
        assertEquals(emptyMap(), sensorAssociationDefaults(null))
        assertEquals(emptyMap(), sensorAssociationDefaults("  "))
        assertEquals(emptyMap(), sensorAssociationDefaults("  ", "  "))
    }
}
