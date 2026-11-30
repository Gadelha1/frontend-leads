package br.com.semesperanca.frontendleads.presentation.leads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.CreateLeadRequestDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgentDto
import br.com.semesperanca.frontendleads.data.dto.UpdateLeadRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.UserApi
import br.com.semesperanca.frontendleads.domain.repository.LeadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LeadFormUiState(
    val agents: List<RealEstateAgentDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class LeadFormViewModel(
    private val repository: LeadRepository,
    private val userApi: UserApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeadFormUiState())
    val uiState: StateFlow<LeadFormUiState> = _uiState.asStateFlow()

    init {
        loadAgents()
    }

    private fun loadAgents() {
        viewModelScope.launch {
            when (val result = userApi.listAgents()) {
                is ApiResult.Success -> _uiState.update { it.copy(agents = result.data.content) }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun create(
        request: CreateLeadRequestDto,
        onSuccess: () -> Unit,
    ) {
        val validationError = validate(request.name, request.realEstateAgentId)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.create(request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    fun update(
        id: String,
        request: UpdateLeadRequestDto,
        onSuccess: () -> Unit,
    ) {
        val validationError = validate(request.name ?: "", agentId = null)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.update(id, request)) {
                is ApiResult.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }

    private fun validate(
        name: String,
        agentId: String?,
    ): String? =
        when {
            name.isBlank() -> "Informe o nome do lead."
            agentId != null && agentId.isBlank() -> "Selecione um corretor antes de gravar."
            else -> null
        }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
