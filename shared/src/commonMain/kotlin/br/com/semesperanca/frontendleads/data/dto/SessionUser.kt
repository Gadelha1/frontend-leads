package br.com.semesperanca.frontendleads.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class SessionUser(
    val id: String? = null,
    val role: String? = null,
    val email: String? = null,
)
