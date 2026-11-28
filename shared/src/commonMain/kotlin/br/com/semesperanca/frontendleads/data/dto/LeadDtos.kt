package br.com.semesperanca.frontendleads.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class LeadDto(
    val id: String? = null,
    val realEstateAgencyId: String? = null,
    val realEstateAgentId: String? = null,
    val portalId: String? = null,
    val funnelStageId: String? = null,
    val originLeadId: String? = null,
    val originListingId: String? = null,
    val leadOrigin: String? = null,
    val clientListingId: String? = null,
    val name: String? = null,
    val email: String? = null,
    val phone: Long? = null,
    val message: String? = null,
    val temperature: String? = null,
    val transactionType: String? = null,
    val source: String? = null,
    val status: String? = null,
    val insightId: String? = null,
    val timestamp: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class CreateLeadRequestDto(
    val realEstateAgencyId: String? = null,
    val name: String,
    val realEstateAgentId: String? = null,
    val portalId: String? = null,
    val funnelStageId: String? = null,
    val originLeadId: String? = null,
    val originListingId: String? = null,
    val leadOrigin: String? = null,
    val clientListingId: String? = null,
    val email: String? = null,
    val phoneNumber: Long? = null,
    val message: String? = null,
    val temperature: String? = null,
    val transactionType: String? = null,
    val source: String? = null,
    val status: String? = "new",
)

@Serializable
data class UpdateLeadRequestDto(
    val name: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null,
    val message: String? = null,
    val temperature: String? = null,
    val transactionType: String? = null,
    val source: String? = null,
    val status: String? = null,
    val realEstateAgentId: String? = null,
    val funnelStageId: String? = null,
)