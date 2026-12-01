package br.com.semesperanca.frontendleads.data.remote

import br.com.semesperanca.frontendleads.data.dto.BranchOwnerDto
import br.com.semesperanca.frontendleads.data.dto.CreateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.CreateManagerRequest
import br.com.semesperanca.frontendleads.data.dto.ManagerDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgentDto
import br.com.semesperanca.frontendleads.data.dto.ResetPasswordRequest
import br.com.semesperanca.frontendleads.data.dto.SpringPageDto
import br.com.semesperanca.frontendleads.data.dto.UpdateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateManagerRequest
import io.ktor.client.request.parameter

class UserApi(
    private val client: ApiClient,
) {
    suspend fun listAgents(): ApiResult<SpringPageDto<RealEstateAgentDto>> =
        client.get("/real-estate-agents") {
            parameter("page", 0)
            parameter("size", 500)
        }

    suspend fun listManagers(): ApiResult<SpringPageDto<ManagerDto>> =
        client.get("/managers") {
            parameter("page", 0)
            parameter("size", 500)
        }

    suspend fun listBranchOwners(): ApiResult<SpringPageDto<BranchOwnerDto>> =
        client.get("/branch-owners") {
            parameter("page", 0)
            parameter("size", 500)
        }

    suspend fun createAgent(body: CreateAgentRequest): ApiResult<RealEstateAgentDto> =
        client.post("/real-estate-agents", body)

    suspend fun createManager(body: CreateManagerRequest): ApiResult<ManagerDto> =
        client.post("/managers", body)

    suspend fun createBranchOwner(body: CreateBranchOwnerRequest): ApiResult<BranchOwnerDto> =
        client.post("/branch-owners", body)

    suspend fun updateAgent(id: String, body: UpdateAgentRequest): ApiResult<RealEstateAgentDto> =
        client.put("/real-estate-agents/$id", body)

    suspend fun updateManager(id: String, body: UpdateManagerRequest): ApiResult<ManagerDto> =
        client.put("/managers/$id", body)

    suspend fun updateBranchOwner(id: String, body: UpdateBranchOwnerRequest): ApiResult<BranchOwnerDto> =
        client.put("/branch-owners/$id", body)

    suspend fun toggleActiveAgent(id: String): ApiResult<Unit> =
        client.patch("/real-estate-agents/$id/toggle-active")

    suspend fun toggleActiveManager(id: String): ApiResult<Unit> =
        client.patch("/managers/$id/toggle-active")

    suspend fun toggleActiveBranchOwner(id: String): ApiResult<Unit> =
        client.patch("/branch-owners/$id/toggle-active")

    suspend fun deleteAgent(id: String): ApiResult<Unit> =
        client.delete("/real-estate-agents/$id")

    suspend fun deleteManager(id: String): ApiResult<Unit> =
        client.delete("/managers/$id")

    suspend fun deleteBranchOwner(id: String): ApiResult<Unit> =
        client.delete("/branch-owners/$id")

    suspend fun resetPasswordAgent(id: String, body: ResetPasswordRequest): ApiResult<Unit> =
        client.patch("/real-estate-agents/$id/reset-password", body)

    suspend fun resetPasswordManager(id: String, body: ResetPasswordRequest): ApiResult<Unit> =
        client.patch("/managers/$id/reset-password", body)
}
