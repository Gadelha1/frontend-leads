package br.com.semesperanca.frontendleads.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class PropertySensorDto(
    val id: String? = null,
    val propertyId: String,
    val deviceId: String,
    val label: String? = null,
    val active: Boolean = true,
    val samplingIntervalSeconds: Int? = null,
    val installedAt: String? = null,
    val createdAt: String? = null,
)

@Serializable
data class SensorMetricDto(
    val deviceId: String,
    val temperature: Double,
    val humidity: Double,
    val luminosity: Double,
    val batteryLevel: Int? = null,
    val isValid: Boolean = true,
    val recordedAt: String? = null,
)

@Serializable
data class BindPropertySensorRequestDto(
    val propertyId: String,
    val deviceId: String,
)

@Serializable
data class UpdatePropertySensorRequestDto(
    val label: String? = null,
    val active: Boolean? = null,
)

@Serializable
data class SensorReadingDto(
    val deviceId: String,
    val temperature: Double? = null,
    val humidity: Double? = null,
    val luminosity: Double? = null,
    val recordedAt: String? = null,
)

@Serializable
data class SensorPropertyMetricDto(
    val propertyId: String,
    val propertyTitle: String? = null,
    val deviceId: String,
    val temperature: Double? = null,
    val humidity: Double? = null,
    val luminosity: Double? = null,
    val recordedAt: String? = null,
)

@Serializable
data class HourlySensorMetricDto(
    val bucketStart: String? = null,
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
