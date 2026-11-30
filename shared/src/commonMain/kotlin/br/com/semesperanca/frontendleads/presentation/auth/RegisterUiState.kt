package br.com.semesperanca.frontendleads.presentation.auth

data class RegisterUiState(
    val values: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
