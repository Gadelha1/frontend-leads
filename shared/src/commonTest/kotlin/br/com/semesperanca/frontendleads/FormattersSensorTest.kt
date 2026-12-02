package br.com.semesperanca.frontendleads

import br.com.semesperanca.frontendleads.presentation.ui.Formatters
import kotlin.test.Test
import kotlin.test.assertEquals

class FormattersSensorTest {

    @Test
    fun formatMetricWithDecimal() {
        assertEquals("23,7 °C", Formatters.formatMetric(23.7, "°C"))
    }

    @Test
    fun formatMetricWithoutDecimal() {
        assertEquals("77 %", Formatters.formatMetric(77.1, "%", decimals = 0))
    }

    @Test
    fun formatMetricNegativeWithTwoDecimals() {
        assertEquals("-1,25 °C", Formatters.formatMetric(-1.25, "°C", decimals = 2))
    }

    @Test
    fun formatMetricNull() {
        assertEquals("—", Formatters.formatMetric(null, "°C"))
    }

    @Test
    fun formatRecordedAtFromIso() {
        assertEquals("30/11 às 12:34", Formatters.formatRecordedAt("2026-11-30T12:34:56Z"))
    }

    @Test
    fun formatRecordedAtBlank() {
        assertEquals("—", Formatters.formatRecordedAt(""))
        assertEquals("—", Formatters.formatRecordedAt(null))
    }
}
