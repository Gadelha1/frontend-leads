package br.com.semesperanca.frontendleads.presentation.agencies

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.RealEstateAgencyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RealEstateAgenciesUiState(
    val agencies: List<RealEstateAgencyDto> = emptyList(),
    val formValues: Map<String, String> = realEstateAgencyFormDefaults(),
    val editingId: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
)

class RealEstateAgencyViewModel(
    private val repository: RealEstateAgencyRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RealEstateAgenciesUiState())
    val uiState: StateFlow<RealEstateAgenciesUiState> = _uiState.asStateFlow()

    private var originalFormValues: Map<String, String> = realEstateAgencyFormDefaults()

    fun loadAgencies() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = repository.findAll()) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(
                            agencies = result.data,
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
                            agencies = result.data,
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
        val defaults = realEstateAgencyFormDefaults()
        originalFormValues = defaults
        _uiState.update {
            it.copy(
                formValues = defaults,
                editingId = null,
                error = null,
                successMessage = null,
            )
        }
    }

    fun startEdit(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, editingId = id) }
            when (val result = repository.findById(id)) {
                is ApiResult.Success -> {
                    val values = realEstateAgencyFormDefaults(result.data)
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
        val validationError = validate(values)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        val id = state.editingId
        if (id == null) {
            submit(
                successMessage = "Agência cadastrada com sucesso!",
                onSuccess = onSuccess,
            ) {
                repository.create(toCreateRealEstateAgencyRequest(values))
            }
        } else {
            submit(
                successMessage = "Agência atualizada com sucesso!",
                onSuccess = onSuccess,
            ) {
                repository.update(id, toUpdateRealEstateAgencyRequest(values))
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
                            successMessage = "Agência removida.",
                        )
                    }
                    loadAgencies()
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

    private fun submit(
        successMessage: String,
        onSuccess: () -> Unit,
        call: suspend () -> ApiResult<RealEstateAgencyDto>,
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
                    loadAgencies()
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

    private fun validate(values: Map<String, String>): String? {
        val name = values["name"].orEmpty().trim()
        val cnpj = values["cnpj"].orEmpty().trim()
        val email = values["email"].orEmpty().trim()
        return when {
            name.length < 3 -> "Informe o nome da agência (mínimo 3 caracteres)."
            cnpj.isBlank() -> "Informe o CNPJ."
            cnpj.length > 18 -> "CNPJ deve ter no máximo 18 caracteres."
            email.isBlank() || !email.contains("@") -> "Informe um e-mail válido."
            else -> null
        }
    }
}
