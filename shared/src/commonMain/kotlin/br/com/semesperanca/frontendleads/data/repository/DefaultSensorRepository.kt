package br.com.semesperanca.frontendleads.data.repository

import br.com.semesperanca.frontendleads.data.dto.PropertySensorDto
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
import br.com.semesperanca.frontendleads.data.dto.SensorPropertyMetricDetailDto
import br.com.semesperanca.frontendleads.data.dto.SensorPropertyMetricDto
import br.com.semesperanca.frontendleads.data.dto.UpdatePropertySensorRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.SensorApi
import br.com.semesperanca.frontendleads.domain.repository.SensorRepository

class DefaultSensorRepository(private val sensorApi: SensorApi) : SensorRepository {
    override suspend fun listBindings(): ApiResult<List<PropertySensorDto>> = sensorApi.listBindings()

    override suspend fun listReadings(): ApiResult<List<SensorMetricDto>> = sensorApi.listReadings()

    override suspend fun reading(deviceId: String): ApiResult<SensorMetricDto> = sensorApi.reading(deviceId)

    override suspend fun listMetrics(propertyId: String?): ApiResult<List<SensorPropertyMetricDto>> =
        sensorApi.listMetrics(propertyId)

    override suspend fun metricsDetail(
        propertyId: String,
        hours: Int,
    ): ApiResult<SensorPropertyMetricDetailDto> = sensorApi.metricsDetail(propertyId, hours)

    override suspend fun bindSensor(
        propertyId: String,
        deviceId: String,
    ): ApiResult<PropertySensorDto> = sensorApi.bind(propertyId, deviceId)

    override suspend fun unbindSensor(propertyId: String): ApiResult<Unit> = sensorApi.unbind(propertyId)

    override suspend fun updateBinding(
        id: String,
        request: UpdatePropertySensorRequestDto,
    ): ApiResult<PropertySensorDto> = sensorApi.updateBinding(id, request)

    override suspend fun deleteBinding(id: String): ApiResult<Unit> = sensorApi.deleteBinding(id)
}
