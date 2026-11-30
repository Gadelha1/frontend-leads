package br.com.semesperanca.frontendleads.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegisterViewModel(
    private val repository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState(values = registerFormDefaults()))
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onValueChange(key: String, value: String) {
        _uiState.update { it.copy(values = it.values + (key to value), error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun register(onSuccess: () -> Unit) {
        val current = _uiState.value
        if (current.isLoading) return

        val validationError = validateRegisterForm(current.values)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        val request = toRegisterRequest(current.values)

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = repository.register(request)) {
                is ApiResult.Success -> {
                    _uiState.update {
                        it.copy(isLoading = false, values = registerFormDefaults(), error = null)
                    }
                    onSuccess()
                }
                is ApiResult.Error -> _uiState.update {
                    it.copy(isLoading = false, error = result.message)
                }
            }
        }
    }
}
