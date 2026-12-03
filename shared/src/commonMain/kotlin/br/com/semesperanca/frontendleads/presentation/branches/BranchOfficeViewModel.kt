package br.com.semesperanca.frontendleads.presentation.branches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.BranchOfficeRepository
import br.com.semesperanca.frontendleads.domain.repository.UserRepository
import br.com.semesperanca.frontendleads.domain.repository.UserSummary
import br.com.semesperanca.frontendleads.domain.repository.UserType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BranchOfficesUiState(
    val offices: List<BranchOfficeDto> = emptyList(),
    val branchOwners: List<UserSummary> = emptyList(),
    val formValues: Map<String, String> = branchOfficeFormDefaults(),
    val editingId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

class BranchOfficeViewModel(
    private val repository: BranchOfficeRepository,
    private val userRepository: UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BranchOfficesUiState())
    val uiState: StateFlow<BranchOfficesUiState> = _uiState.asStateFlow()

    private var originalFormValues: Map<String, String> = branchOfficeFormDefaults()

    fun loadOffices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.findAll()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            offices = result.data,
                            isLoading = false,
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    fun search(name: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.search(name)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            offices = result.data,
                            isLoading = false,
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    fun startCreate() {
        val defaults = branchOfficeFormDefaults()
        originalFormValues = defaults
        _uiState.update {
            it.copy(
                formValues = defaults,
                editingId = null,
                error = null,
                successMessage = null,
            )
        }
        loadBranchOwners()
    }

    fun startEdit(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, editingId = id) }
            when (val result = repository.findById(id)) {
                is ApiResult.Success -> {
                    val values = branchOfficeFormDefaults(result.data)
                    originalFormValues = values
                    _uiState.update {
                        it.copy(
                            formValues = values,
                            isLoading = false,
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    fun onFieldChange(
        key: String,
        value: String,
    ) {
        _uiState.update {
            it.copy(
                formValues = it.formValues + (key to value),
                error = null,
            )
        }
    }

    fun clearFields() {
        _uiState.update {
            it.copy(
                formValues = originalFormValues,
                error = null,
            )
        }
    }

    fun save(onSuccess: () -> Unit) {
        val state = _uiState.value
        val values = state.formValues
        val id = state.editingId
        val validationError = validate(values, isEditing = id != null)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        if (id == null) {
            submit(
                successMessage = "Filial cadastrada com sucesso!",
                onSuccess = onSuccess,
            ) {
                repository.create(toCreateBranchOfficeRequest(values))
            }
        } else {
            submit(
                successMessage = "Filial atualizada com sucesso!",
                onSuccess = onSuccess,
            ) {
                repository.update(id, toUpdateBranchOfficeRequest(values))
            }
        }
    }

    fun toggleActive(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.toggleActive(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Situação da filial alterada.",
                        )
                    }
                    loadOffices()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.delete(id)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Filial removida.",
                        )
                    }
                    loadOffices()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }

    private fun loadBranchOwners() {
        viewModelScope.launch {
            when (val result = userRepository.listUsers()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            branchOwners =
                                result.data.filter { user ->
                                    user.type == UserType.BRANCH_OWNER && user.active
                                },
                        )
                    }
                }

                is ApiResult.Error -> {
                    _uiState.update { it.copy(error = result.message) }
                }
            }
        }
    }

    private fun submit(
        successMessage: String,
        onSuccess: () -> Unit,
        call: suspend () -> ApiResult<BranchOfficeDto>,
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null) }
            when (val result = call()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            successMessage = successMessage,
                        )
                    }
                    loadOffices()
                    onSuccess()
                }

                is ApiResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            error = result.message,
                        )
                    }
                }
            }
        }
    }

    private fun validate(
        values: Map<String, String>,
        isEditing: Boolean,
    ): String? {
        val name = values["name"].orEmpty().trim()
        val branchOwnerId = values["branchOwnerId"].orEmpty().trim()
        return when {
            name.length < 2 -> "Informe o nome da filial (mínimo 2 caracteres)."
            !isEditing && branchOwnerId.isBlank() -> "Selecione o responsável pela filial."
            else -> null
        }
    }
}
