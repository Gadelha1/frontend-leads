package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.PropertyRepository
import br.com.semesperanca.frontendleads.domain.repository.SensorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SensorDetailUiState(
    val properties: List<PropertyDto> = emptyList(),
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
}
