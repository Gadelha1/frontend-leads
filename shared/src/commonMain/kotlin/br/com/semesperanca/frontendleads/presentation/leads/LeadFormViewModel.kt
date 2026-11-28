package br.com.semesperanca.frontendleads.presentation.leads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.CreateLeadRequestDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateLeadRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.RealEstateAgencyApi
import br.com.semesperanca.frontendleads.domain.repository.LeadRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LeadFormUiState(
    val agencies: List<RealEstateAgencyDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class LeadFormViewModel(
    private val repository: LeadRepository,
    private val agencyApi: RealEstateAgencyApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LeadFormUiState())
    val uiState: StateFlow<LeadFormUiState> = _uiState.asStateFlow()

    init {
        loadAgencies()
    }

    private fun loadAgencies() {
        viewModelScope.launch {
            when (val result = agencyApi.findAll()) {
                is ApiResult.Success -> _uiState.update { it.copy(agencies = result.data) }
                is ApiResult.Error -> _uiState.update { it.copy(error = result.message) }
            }
        }
    }

    fun create(
        request: CreateLeadRequestDto,
        onSuccess: () -> Unit,
    ) {
        val validationError = validate(request.name, request.realEstateAgencyId)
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
        val validationError = validate(request.name ?: "", agencyId = null)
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
        agencyId: String?,
    ): String? =
        when {
            name.isBlank() -> "Informe o nome do lead."
            agencyId != null && agencyId.isBlank() -> "Selecione uma imobiliária antes de gravar."
            else -> null
        }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }
}
