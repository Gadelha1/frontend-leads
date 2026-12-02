package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
import br.com.semesperanca.frontendleads.data.dto.UpdatePropertySensorRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.PropertyRepository
import br.com.semesperanca.frontendleads.domain.repository.SensorRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Um sensor por dispositivo, seja ele já vinculado ou apenas detectado pelo backend. */
data class SensorListItem(
    val deviceId: String,
    val isBound: Boolean,
    val bindingId: String? = null,
    val propertyId: String? = null,
    val propertyTitle: String? = null,
    val label: String? = null,
    val active: Boolean = true,
    val reading: SensorMetricDto? = null,
) {
    val displayName: String
        get() = label?.takeIf { it.isNotBlank() } ?: deviceId
}

data class SensorsUiState(
    val sensors: List<SensorListItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val updatingDeviceId: String? = null,
    val searchQuery: String = "",
) {
    val displaySensors: List<SensorListItem>
        get() {
            val query = searchQuery.trim().lowercase()
            if (query.isEmpty()) return sensors
            return sensors.filter { sensor ->
                sensor.deviceId.lowercase().contains(query) ||
                    sensor.label.orEmpty().lowercase().contains(query) ||
                    sensor.propertyTitle.orEmpty().lowercase().contains(query)
            }
        }
}

class SensorsViewModel(
    private val sensorRepository: SensorRepository,
    private val propertyRepository: PropertyRepository,
    private val refreshNotifier: SensorRefreshNotifier,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SensorsUiState())
    val uiState: StateFlow<SensorsUiState> = _uiState.asStateFlow()

    init {
        loadSensors()
        viewModelScope.launch {
            refreshNotifier.revision.drop(1).collect { loadSensors() }
        }
    }

    fun loadSensors() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            coroutineScope {
                val bindingsDeferred = async { sensorRepository.listBindings() }
                val readingsDeferred = async { sensorRepository.listReadings() }
                val propertiesDeferred = async { propertyRepository.findAll(size = 500) }

                val bindingsResult = bindingsDeferred.await()
                val readingsResult = readingsDeferred.await()
                val propertiesResult = propertiesDeferred.await()

                val bindings = (bindingsResult as? ApiResult.Success)?.data.orEmpty()
                val readings =
                    (readingsResult as? ApiResult.Success)
                        ?.data
                        .orEmpty()
                        .associateBy { it.deviceId.uppercase() }
                val titles =
                    (propertiesResult as? ApiResult.Success)
                        ?.data
                        ?.properties
                        .orEmpty()
                        .associate { it.id to it.title }

                val warnings =
                    listOfNotNull(
                        (bindingsResult as? ApiResult.Error)?.message,
                        (readingsResult as? ApiResult.Error)?.message,
                        (propertiesResult as? ApiResult.Error)?.message,
                    )

                // Se não há nem vínculos nem leituras, não existe sensor para mostrar.
                if (bindingsResult is ApiResult.Error && readingsResult is ApiResult.Error) {
                    _uiState.update {
                        it.copy(sensors = emptyList(), isLoading = false, error = warnings.firstOrNull())
                    }
                    return@coroutineScope
                }

                val bindingsByDevice = bindings.associateBy { it.deviceId.uppercase() }
                val deviceIds =
                    (bindings.map { it.deviceId } + readings.values.map { it.deviceId })
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .distinctBy { it.uppercase() }

                val sensors =
                    deviceIds
                        .map { deviceId ->
                            val binding = bindingsByDevice[deviceId.uppercase()]
                            SensorListItem(
                                deviceId = deviceId,
                                isBound = binding != null,
                                bindingId = binding?.id,
                                propertyId = binding?.propertyId,
                                propertyTitle =
                                    binding?.propertyId?.let { id ->
                                        titles[id] ?: "Imóvel ${id.take(8)}"
                                    },
                                label = binding?.label,
                                active = binding?.active ?: true,
                                reading = readings[deviceId.uppercase()],
                            )
                        }
                        .sortedWith(
                            compareByDescending<SensorListItem> { it.active }
                                .thenByDescending { it.reading?.recordedAt.orEmpty() },
                        )

                _uiState.update {
                    it.copy(
                        sensors = sensors,
                        isLoading = false,
                        error = warnings.firstOrNull(),
                    )
                }
            }
        }
    }

    /** Ativa/desativa um sensor. Sensores inativos continuam na lista, porém em card cinza. */
    fun setSensorActive(
        sensor: SensorListItem,
        active: Boolean,
    ) {
        val bindingId = sensor.bindingId ?: return
        if (_uiState.value.updatingDeviceId != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(updatingDeviceId = sensor.deviceId, error = null, successMessage = null) }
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
                            updatingDeviceId = null,
                            successMessage = if (active) "Sensor ativado." else "Sensor desativado.",
                        )
                    }
                    refreshNotifier.notifyChanged()
                }

                is ApiResult.Error ->
                    _uiState.update {
                        it.copy(updatingDeviceId = null, error = translateActionError(result))
                    }
            }
        }
    }

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }

    private fun translateActionError(error: ApiResult.Error): String =
        when (error.status) {
            401 -> "Sessão expirada. Faça login novamente."
            403 -> "Você não tem permissão para alterar sensores."
            404 -> "Sensor não encontrado. Atualize a lista e tente novamente."
            else -> error.message
        }
}
