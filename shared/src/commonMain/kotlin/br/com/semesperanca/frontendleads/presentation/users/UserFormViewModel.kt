package br.com.semesperanca.frontendleads.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.CreateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.CreateManagerRequest
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateManagerRequest
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.BranchOfficeApi
import br.com.semesperanca.frontendleads.data.remote.RealEstateAgencyApi
import br.com.semesperanca.frontendleads.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UserSaveRequest {
    data class CreateAgent(val request: CreateAgentRequest) : UserSaveRequest
    data class CreateManager(val request: CreateManagerRequest) : UserSaveRequest
    data class CreateBranchOwner(val request: CreateBranchOwnerRequest) : UserSaveRequest
    data class UpdateAgent(val id: String, val request: UpdateAgentRequest) : UserSaveRequest
    data class UpdateManager(val id: String, val request: UpdateManagerRequest) : UserSaveRequest
    data class UpdateBranchOwner(val id: String, val request: UpdateBranchOwnerRequest) : UserSaveRequest
}

data class UserFormUiState(
    val values: Map<String, String> = userFormDefaults(),
    val initialValues: Map<String, String> = userFormDefaults(),
    val branchOffices: List<BranchOfficeDto> = emptyList(),
    val agencies: List<RealEstateAgencyDto> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class UserFormViewModel(
    private val repository: UserRepository,
    private val branchOfficeApi: BranchOfficeApi,
    private val agencyApi: RealEstateAgencyApi,
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserFormUiState())
    val uiState: StateFlow<UserFormUiState> = _uiState.asStateFlow()

    fun initialize(initialValues: Map<String, String>) {
        val values = initialValues.ifEmpty { userFormDefaults() }
        _uiState.update { it.copy(values = values, initialValues = values) }
        loadLookups()
    }

    private fun loadLookups() {
        viewModelScope.launch {
            val offices = branchOfficeApi.findAll()
            val agencies = agencyApi.findAll()
            val error =
                (offices as? ApiResult.Error)?.message ?: (agencies as? ApiResult.Error)?.message
            _uiState.update {
                it.copy(
                    branchOffices = (offices as? ApiResult.Success)?.data ?: emptyList(),
                    agencies = (agencies as? ApiResult.Success)?.data ?: emptyList(),
                    error = error,
                )
            }
        }
    }

    fun onFieldChange(key: String, value: String) {
        _uiState.update { it.copy(values = it.values + (key to value), error = null) }
    }

    fun clearFields() {
        _uiState.update { it.copy(values = it.initialValues, error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun save(id: String?, onSuccess: () -> Unit) {
        val values = _uiState.value.values
        val validationError = validateUserForm(values, isEditing = id != null)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        val role = userFormRole(values)
        val request =
            when (role) {
                UserRole.REAL_ESTATE_AGENT ->
                    if (id == null) {
                        UserSaveRequest.CreateAgent(toCreateAgentRequest(values))
                    } else {
                        UserSaveRequest.UpdateAgent(id, toUpdateAgentRequest(values))
                    }
                UserRole.MANAGER ->
                    if (id == null) {
                        UserSaveRequest.CreateManager(toCreateManagerRequest(values))
                    } else {
                        UserSaveRequest.UpdateManager(id, toUpdateManagerRequest(values))
                    }
                UserRole.BRANCH_OWNER ->
                    if (id == null) {
                        UserSaveRequest.CreateBranchOwner(toCreateBranchOwnerRequest(values))
                    } else {
                        UserSaveRequest.UpdateBranchOwner(id, toUpdateBranchOwnerRequest(values))
                    }
            }
        submit(request, onSuccess)
    }

    private fun submit(request: UserSaveRequest, onSuccess: () -> Unit) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result =
                when (request) {
                    is UserSaveRequest.CreateAgent -> repository.createAgent(request.request)
                    is UserSaveRequest.CreateManager -> repository.createManager(request.request)
                    is UserSaveRequest.CreateBranchOwner -> repository.createBranchOwner(request.request)
                    is UserSaveRequest.UpdateAgent -> repository.updateAgent(request.id, request.request)
                    is UserSaveRequest.UpdateManager -> repository.updateManager(request.id, request.request)
                    is UserSaveRequest.UpdateBranchOwner ->
                        repository.updateBranchOwner(request.id, request.request)
                }

            when (result) {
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
}
