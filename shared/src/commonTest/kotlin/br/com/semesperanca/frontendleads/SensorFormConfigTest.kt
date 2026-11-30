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
    fun associationFormHasOnlyPropertyDropdown() {
        val fields = sensorAssociationSections(listOf(property)).flatMap { it.fields }

        assertEquals(1, fields.size)
        assertEquals("propertyId", fields.single().key)
        assertEquals(FormFieldType.DROPDOWN, fields.single().type)
        assertTrue(fields.single().required)
        assertEquals("prop-1", fields.single().options.single().value)
        assertEquals("Apartamento Centro", fields.single().options.single().label)
    }

    @Test
    fun defaultsPreFillBoundProperty() {
        assertEquals(mapOf("propertyId" to "prop-1"), sensorAssociationDefaults("prop-1"))
        assertEquals(emptyMap(), sensorAssociationDefaults(null))
        assertEquals(emptyMap(), sensorAssociationDefaults("  "))
    }
}
