package br.com.semesperanca.frontendleads.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.domain.repository.AuthRepository
import br.com.semesperanca.frontendleads.domain.repository.UserRepository
import br.com.semesperanca.frontendleads.domain.repository.UserType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PasswordUiState(
    val values: Map<String, String> = passwordFormDefaults(),
    val isReset: Boolean = false,
    val targetId: String? = null,
    val targetType: String? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
)

class PasswordViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordUiState())
    val uiState: StateFlow<PasswordUiState> = _uiState.asStateFlow()

    fun initialize(isReset: Boolean, targetId: String?, targetType: String?) {
        _uiState.update {
            it.copy(
                values = passwordFormDefaults(),
                isReset = isReset,
                targetId = targetId,
                targetType = targetType,
                error = null,
            )
        }
    }

    fun onFieldChange(key: String, value: String) {
        _uiState.update { it.copy(values = it.values + (key to value), error = null) }
    }

    fun clearFields() {
        _uiState.update { it.copy(values = passwordFormDefaults(), error = null) }
    }

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun save(onSuccess: () -> Unit) {
        val state = _uiState.value
        val validationError = validatePasswordForm(state.values, state.isReset)
        if (validationError != null) {
            _uiState.update { it.copy(error = validationError) }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            val result =
                if (state.isReset) {
                    val type = runCatching { UserType.valueOf(state.targetType.orEmpty()) }.getOrNull()
                    val id = state.targetId
                    when {
                        id.isNullOrBlank() || type == null || type == UserType.BRANCH_OWNER -> {
                            _uiState.update {
                                it.copy(
                                    isLoading = false,
                                    error = "Não é possível redefinir a senha deste usuário",
                                )
                            }
                            return@launch
                        }
                        else -> userRepository.resetPassword(id, type, toResetPasswordRequest(state.values))
                    }
                } else {
                    authRepository.changePassword(toChangePasswordRequest(state.values))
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
