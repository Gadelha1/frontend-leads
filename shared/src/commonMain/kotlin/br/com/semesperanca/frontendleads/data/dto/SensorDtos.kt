package br.com.semesperanca.frontendleads.data.dto

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

/** Espelha `PropertySensorResponse` do backend, inclusive os ids. */
@Serializable
data class PropertySensorDto(
    val id: String? = null,
    val propertyId: String,
    val deviceId: String,
    val label: String? = null,
    val active: Boolean = true,
    val samplingIntervalSeconds: Int? = null,
    val installedAt: LocalDateTime? = null,
    val createdAt: Instant? = null,
)

/** Espelha `SensorMetricResponse` do backend. */
@Serializable
data class SensorMetricDto(
    val deviceId: String,
    val temperature: Double,
    val humidity: Double,
    val luminosity: Double,
    val batteryLevel: Int? = null,
    val isValid: Boolean = true,
    val recordedAt: Instant? = null,
)

@Serializable
data class BindPropertySensorRequestDto(
    val propertyId: String,
    val deviceId: String,
)

@Serializable
data class SensorReadingDto(
    val deviceId: String,
    val temperature: Double? = null,
    val humidity: Double? = null,
    val luminosity: Double? = null,
    val recordedAt: Instant? = null,
)

@Serializable
data class SensorPropertyMetricDto(
    val propertyId: String,
    val propertyTitle: String? = null,
    val deviceId: String,
    val temperature: Double? = null,
    val humidity: Double? = null,
    val luminosity: Double? = null,
    val recordedAt: Instant? = null,
)

@Serializable
data class HourlySensorMetricDto(
    val bucketStart: Instant? = null,
    val sampleCount: Int = 0,
    val temperatureAvg: Double? = null,
    val temperatureMin: Double? = null,
    val temperatureMax: Double? = null,
    val humidityAvg: Double? = null,
    val humidityMin: Double? = null,
    val humidityMax: Double? = null,
    val luminosityAvg: Double? = null,
    val luminosityMin: Double? = null,
    val luminosityMax: Double? = null,
    val partial: Boolean = false,
)

@Serializable
data class SensorPropertyMetricDetailDto(
    val propertyId: String,
    val propertyTitle: String? = null,
    val deviceId: String,
    val latest: SensorReadingDto? = null,
    val history: List<HourlySensorMetricDto> = emptyList(),
)
