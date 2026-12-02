package br.com.semesperanca.frontendleads.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class ManagerDto(
    val id: String? = null,
    val name: String? = null,
    val email: String? = null,
    val branchOfficeId: String? = null,
    val role: String? = null,
    val active: Boolean? = null,
    val createdAt: String? = null,
)
