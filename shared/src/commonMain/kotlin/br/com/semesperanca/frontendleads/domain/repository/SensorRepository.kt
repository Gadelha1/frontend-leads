package br.com.semesperanca.frontendleads.domain.repository

import br.com.semesperanca.frontendleads.data.dto.PropertySensorDto
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
import br.com.semesperanca.frontendleads.data.dto.SensorPropertyMetricDetailDto
import br.com.semesperanca.frontendleads.data.dto.SensorPropertyMetricDto
import br.com.semesperanca.frontendleads.data.dto.UpdatePropertySensorRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult

interface SensorRepository {
    suspend fun listBindings(): ApiResult<List<PropertySensorDto>>

    suspend fun listReadings(): ApiResult<List<SensorMetricDto>>

    suspend fun reading(deviceId: String): ApiResult<SensorMetricDto>

    suspend fun listMetrics(propertyId: String? = null): ApiResult<List<SensorPropertyMetricDto>>

    suspend fun metricsDetail(
        propertyId: String,
        hours: Int = 24,
    ): ApiResult<SensorPropertyMetricDetailDto>

    suspend fun bindSensor(propertyId: String, deviceId: String): ApiResult<PropertySensorDto>

    suspend fun unbindSensor(propertyId: String): ApiResult<Unit>

    suspend fun updateBinding(id: String, request: UpdatePropertySensorRequestDto): ApiResult<PropertySensorDto>

    suspend fun deleteBinding(id: String): ApiResult<Unit>
}
