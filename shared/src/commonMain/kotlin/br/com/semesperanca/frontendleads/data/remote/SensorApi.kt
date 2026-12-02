package br.com.semesperanca.frontendleads.data.remote

import br.com.semesperanca.frontendleads.data.dto.BindPropertySensorRequestDto
import br.com.semesperanca.frontendleads.data.dto.PropertySensorDto
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
import br.com.semesperanca.frontendleads.data.dto.SensorPropertyMetricDetailDto
import br.com.semesperanca.frontendleads.data.dto.SensorPropertyMetricDto
import br.com.semesperanca.frontendleads.data.dto.UpdatePropertySensorRequestDto
import io.ktor.client.request.parameter

class SensorApi(private val client: ApiClient) {

    suspend fun listBindings(): ApiResult<List<PropertySensorDto>> =
        client.get("/property-sensors")

    suspend fun listReadings(): ApiResult<List<SensorMetricDto>> =
        client.get("/sensors")

    /** Última leitura registrada por um dispositivo específico. */
    suspend fun reading(deviceId: String): ApiResult<SensorMetricDto> =
        client.get("/sensors/$deviceId")

    suspend fun listMetrics(propertyId: String? = null): ApiResult<List<SensorPropertyMetricDto>> =
        client.get("/sensor-property-metrics") {
            propertyId?.let { parameter("propertyId", it) }
        }

    suspend fun metricsDetail(
        propertyId: String,
        hours: Int = 24,
    ): ApiResult<SensorPropertyMetricDetailDto> =
        client.get("/sensor-property-metrics/$propertyId") {
            parameter("hours", hours)
        }

    suspend fun bind(
        propertyId: String,
        deviceId: String,
    ): ApiResult<PropertySensorDto> =
        client.post(
            "/property-sensors",
            BindPropertySensorRequestDto(propertyId = propertyId, deviceId = deviceId),
        )

    suspend fun unbind(propertyId: String): ApiResult<Unit> =
        client.delete("/sensor-property-metrics/$propertyId")

    /** Atualiza label e situação (ativo/inativo) de um vínculo sensor <-> imóvel. */
    suspend fun updateBinding(
        id: String,
        request: UpdatePropertySensorRequestDto,
    ): ApiResult<PropertySensorDto> = client.put("/property-sensors/$id", request)

    /** Remove o vínculo sensor <-> imóvel mantendo o dispositivo e suas leituras. */
    suspend fun deleteBinding(id: String): ApiResult<Unit> = client.delete("/property-sensors/$id")
}
