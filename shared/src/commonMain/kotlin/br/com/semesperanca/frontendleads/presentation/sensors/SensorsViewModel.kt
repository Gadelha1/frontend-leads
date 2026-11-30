package br.com.semesperanca.frontendleads.presentation.sensors

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.SensorMetricDto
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
    val propertyId: String? = null,
    val propertyTitle: String? = null,
    val reading: SensorMetricDto? = null,
)

data class SensorsUiState(
    val sensors: List<SensorListItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
) {
    val displaySensors: List<SensorListItem>
        get() {
            val query = searchQuery.trim().lowercase()
            if (query.isEmpty()) return sensors
            return sensors.filter { sensor ->
                sensor.deviceId.lowercase().contains(query) ||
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
                                propertyId = binding?.propertyId,
                                propertyTitle =
                                    binding?.propertyId?.let { id ->
                                        titles[id] ?: "Imóvel ${id.take(8)}"
                                    },
                                reading = readings[deviceId.uppercase()],
                            )
                        }
                        .sortedByDescending { it.reading?.recordedAt.orEmpty() }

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

    fun onSearchChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null) }
    }
}
