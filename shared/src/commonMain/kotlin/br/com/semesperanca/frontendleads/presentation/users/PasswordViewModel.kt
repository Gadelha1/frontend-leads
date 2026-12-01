package br.com.semesperanca.frontendleads.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordUiState(
    val values: Map<String, String> = passwordFormDefaults(),
    val isLoading: Boolean = false,
    val error: String? = null,
)

class PasswordViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordUiState())
    val uiState: StateFlow<PasswordUiState> = _uiState.asStateFlow()

    fun initialize() {
        _uiState.update { it.copy(values = passwordFormDefaults(), error = null) }
    }

    fun onFieldChange(key: String, value: String) {
        _uiState.update { it.copy(values = it.values + (key to value), error = null) }
    }

    fun clearFields() {
        _uiState.update { it.copy(values = passwordFormDefaults(), error = null) }
    }

    fun save(onSuccess: () -> Unit) {
        val values = _uiState.value.values
        val validationError = validatePasswordForm(values, isReset = false)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = authRepository.changePassword(toChangePasswordRequest(values))) {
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
