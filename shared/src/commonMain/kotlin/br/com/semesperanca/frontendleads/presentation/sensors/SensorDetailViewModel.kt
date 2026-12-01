package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.PropertyRepository
import br.com.semesperanca.frontendleads.domain.repository.SensorRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private const val METRICS_REFRESH_INTERVAL_MS = 30_000L

data class SensorDetailUiState(
    val properties: List<PropertyDto> = emptyList(),
    val reading: SensorMetricDto? = null,
    val isLoadingReading: Boolean = false,
    val metricsError: String? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val success: SensorAssociationSuccess? = null,
)

data class SensorAssociationSuccess(
    val propertyTitle: String,
    val deviceId: String,
)

class SensorDetailViewModel(
    private val sensorRepository: SensorRepository,
    private val propertyRepository: PropertyRepository,
    private val refreshNotifier: SensorRefreshNotifier,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorDetailUiState())
    val uiState: StateFlow<SensorDetailUiState> = _uiState.asStateFlow()

    private var refreshJob: Job? = null

    init {
        loadProperties()
    }

    fun loadProperties() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = propertyRepository.findAll(size = 500)) {
                is ApiResult.Success ->
                    _uiState.update {
                        it.copy(properties = result.data.properties, isLoading = false)
                    }

                is ApiResult.Error ->
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
            }
        }
    }

    /** Busca sempre pelo id da rota atual, não por um estado guardado do ViewModel. */
    fun loadMetrics(deviceId: String) {
        val cleanDeviceId = deviceId.trim()
        if (cleanDeviceId.isBlank()) return

        viewModelScope.launch { fetchMetrics(cleanDeviceId) }
    }

    /** Atualiza a cada 30s enquanto a tela de detalhe estiver visível. */
    fun startAutoRefresh(deviceId: String) {
        val cleanDeviceId = deviceId.trim()
        if (cleanDeviceId.isBlank()) return

        refreshJob?.cancel()
        refreshJob =
            viewModelScope.launch {
                while (isActive) {
                    fetchMetrics(cleanDeviceId)
                    delay(METRICS_REFRESH_INTERVAL_MS)
                }
            }
    }

    fun stopAutoRefresh() {
        refreshJob?.cancel()
        refreshJob = null
    }

    /** Atualização manual: busca agora e reinicia a contagem dos 30s. */
    fun refreshMetrics(deviceId: String) {
        startAutoRefresh(deviceId)
    }

    private suspend fun fetchMetrics(deviceId: String) {
        _uiState.update { it.copy(isLoadingReading = true, metricsError = null) }
        when (val result = sensorRepository.reading(deviceId)) {
            is ApiResult.Success ->
                _uiState.update {
                    it.copy(reading = result.data, isLoadingReading = false, metricsError = null)
                }

            is ApiResult.Error ->
                _uiState.update {
                    it.copy(
                        isLoadingReading = false,
                        metricsError = translateMetricError(result),
                    )
                }
        }
    }

    fun associate(propertyId: String, deviceId: String) {
        val cleanPropertyId = propertyId.trim()
        val cleanDeviceId = deviceId.trim()
        if (cleanPropertyId.isBlank() || cleanDeviceId.isBlank()) {
            _uiState.update { it.copy(error = "Selecione um imóvel para associar o sensor.") }
            return
        }
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null) }
            when (val result = sensorRepository.bindSensor(cleanPropertyId, cleanDeviceId)) {
                is ApiResult.Success -> {
                    val propertyTitle =
                        _uiState.value.properties.firstOrNull { it.id == cleanPropertyId }?.title
                            ?: "Imóvel selecionado"
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            success =
                                SensorAssociationSuccess(
                                    propertyTitle = propertyTitle,
                                    deviceId = result.data.deviceId.ifBlank { cleanDeviceId },
                                ),
                        )
                    }
                    refreshNotifier.notifyChanged()
                }

                is ApiResult.Error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, error = translateError(result))
                    }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, success = null) }
    }

    private fun translateError(error: ApiResult.Error): String =
        when (error.status) {
            401 -> "Sessão expirada. Faça login novamente."
            403 -> "Você não tem permissão para associar sensores."
            500 -> "Não foi possível associar. O imóvel já pode ter um sensor ou o dispositivo já está em uso."
            else -> error.message
        }

    private fun translateMetricError(error: ApiResult.Error): String =
        when (error.status) {
            404 -> "Nenhuma métrica encontrada para este sensor."
            401 -> "Sessão expirada. Faça login novamente."
            else -> "Não foi possível carregar as métricas."
        }
}
