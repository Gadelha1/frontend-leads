package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.PropertyDto
import br.com.semesperanca.frontendleads.data.dto.PropertySensorDto
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
import br.com.semesperanca.frontendleads.data.dto.UpdatePropertySensorRequestDto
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
    val binding: PropertySensorDto? = null,
    val reading: SensorMetricDto? = null,
    val isLoadingReading: Boolean = false,
    val metricsError: String? = null,
    val isLoading: Boolean = false,
    val isLoadingBinding: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val success: SensorDetailMessage? = null,
)

data class SensorDetailMessage(
    val title: String,
    val message: String,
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

    /** Carrega o vínculo atual do dispositivo (label, situação e imóvel). */
    fun loadSensor(deviceId: String) {
        val cleanDeviceId = deviceId.trim()
        if (cleanDeviceId.isBlank()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingBinding = true) }
            when (val result = sensorRepository.listBindings()) {
                is ApiResult.Success -> {
                    val binding = result.data.firstOrNull { it.deviceId.equals(cleanDeviceId, ignoreCase = true) }
                    _uiState.update { it.copy(binding = binding, isLoadingBinding = false) }
                }

                is ApiResult.Error ->
                    _uiState.update {
                        it.copy(isLoadingBinding = false, error = translateError(result))
                    }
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

    /**
     * Salva label e vínculo. Quando o imóvel muda, revincula o dispositivo; caso
     * contrário atualiza somente o label do vínculo existente.
     */
    fun save(
        deviceId: String,
        propertyId: String,
        label: String,
    ) {
        val cleanDeviceId = deviceId.trim()
        val cleanPropertyId = propertyId.trim()
        val cleanLabel = label.trim()
        val current = _uiState.value.binding

        if (cleanDeviceId.isBlank()) return
        if (current != null && !current.active) {
            _uiState.update { it.copy(error = "Ative o sensor antes de associar.") }
            return
        }
        if (cleanPropertyId.isBlank()) {
            _uiState.update { it.copy(error = "Selecione um imóvel para associar o sensor.") }
            return
        }
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, success = null) }

            if (current?.propertyId == cleanPropertyId) {
                updateLabel(current, cleanDeviceId, cleanLabel)
                return@launch
            }

            when (val bindResult = sensorRepository.bindSensor(cleanPropertyId, cleanDeviceId)) {
                is ApiResult.Success -> {
                    val bound = bindResult.data
                    val labelResult =
                        if (bound.id != null && cleanLabel != bound.label.orEmpty()) {
                            sensorRepository.updateBinding(
                                bound.id,
                                UpdatePropertySensorRequestDto(label = cleanLabel),
                            )
                        } else {
                            null
                        }

                    if (labelResult is ApiResult.Error) {
                        _uiState.update {
                            it.copy(
                                isSubmitting = false,
                                binding = bound,
                                error = translateError(labelResult),
                            )
                        }
                        refreshNotifier.notifyChanged()
                        return@launch
                    }

                    val finalBinding = (labelResult as? ApiResult.Success)?.data ?: bound
                    val propertyTitle = propertyTitle(finalBinding.propertyId)
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            binding = finalBinding,
                            success =
                                SensorDetailMessage(
                                    title = "Associação registrada",
                                    message =
                                        "Sensor ${finalBinding.deviceId} associado ao imóvel $propertyTitle.",
                                ),
                        )
                    }
                    refreshNotifier.notifyChanged()
                }

                is ApiResult.Error ->
                    _uiState.update {
                        it.copy(isSubmitting = false, error = translateError(bindResult))
                    }
            }
        }
    }

    private suspend fun updateLabel(
        current: PropertySensorDto,
        deviceId: String,
        label: String,
    ) {
        val bindingId = current.id
        if (bindingId == null) {
            _uiState.update {
                it.copy(isSubmitting = false, error = "Vínculo não encontrado. Atualize a tela e tente novamente.")
            }
            return
        }

        if (label == current.label.orEmpty()) {
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    success =
                        SensorDetailMessage(
                            title = "Dados atualizados",
                            message = "Nenhuma alteração para salvar no sensor $deviceId.",
                        ),
                )
            }
            return
        }

        when (
            val result =
                sensorRepository.updateBinding(
                    bindingId,
                    UpdatePropertySensorRequestDto(label = label),
                )
        ) {
            is ApiResult.Success ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        binding = result.data,
                        success =
                            SensorDetailMessage(
                                title = "Dados atualizados",
                                message = "Sensor ${result.data.deviceId} atualizado.",
                            ),
                    )
                }

            is ApiResult.Error ->
                _uiState.update {
                    it.copy(isSubmitting = false, error = translateError(result))
                }
        }
    }

    /** Remove o vínculo atual; o dispositivo continua existindo, porém sem imóvel. */
    fun disassociate(deviceId: String) {
        val binding = _uiState.value.binding ?: return
        val bindingId = binding.id
        if (bindingId == null) {
            _uiState.update {
                it.copy(error = "Vínculo não encontrado. Atualize a tela e tente novamente.")
            }
            return
        }
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, success = null) }
            when (val result = sensorRepository.deleteBinding(bindingId)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            binding = null,
                            success =
                                SensorDetailMessage(
                                    title = "Sensor desvinculado",
                                    message = "Sensor ${deviceId.trim()} não está mais vinculado a um imóvel.",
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

    /** Ativa ou desativa o sensor. Inativos não podem ser associados. */
    fun setActive(
        deviceId: String,
        active: Boolean,
    ) {
        val binding = _uiState.value.binding ?: return
        val bindingId = binding.id
        if (bindingId == null) {
            _uiState.update {
                it.copy(error = "Vínculo não encontrado. Atualize a tela e tente novamente.")
            }
            return
        }
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, error = null, success = null) }
            when (
                val result =
                    sensorRepository.updateBinding(
                        bindingId,
                        UpdatePropertySensorRequestDto(active = active),
                    )
            ) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            binding = result.data,
                            success =
                                SensorDetailMessage(
                                    title = if (active) "Sensor ativado" else "Sensor desativado",
                                    message =
                                        if (active) {
                                            "Sensor ${deviceId.trim()} ativado. Ele já pode ser associado."
                                        } else {
                                            "Sensor ${deviceId.trim()} desativado. Ele não pode ser associado enquanto estiver inativo."
                                        },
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

    private fun propertyTitle(propertyId: String?): String =
        _uiState.value.properties.firstOrNull { it.id == propertyId }?.title ?: "Imóvel selecionado"

    private fun translateError(error: ApiResult.Error): String =
        when (error.status) {
            401 -> "Sessão expirada. Faça login novamente."
            403 -> "Você não tem permissão para alterar sensores."
            404 -> "Sensor ou imóvel não encontrado."
            409 -> error.message
            500 -> "Não foi possível salvar. O imóvel já pode ter um sensor ou o dispositivo já está em uso."
            else -> error.message
        }

    private fun translateMetricError(error: ApiResult.Error): String =
        when (error.status) {
            404 -> "Nenhuma métrica encontrada para este sensor."
            401 -> "Sessão expirada. Faça login novamente."
            else -> "Não foi possível carregar as métricas."
        }
}
