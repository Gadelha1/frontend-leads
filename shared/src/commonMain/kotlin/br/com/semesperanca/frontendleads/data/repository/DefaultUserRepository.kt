package br.com.semesperanca.frontendleads.data.repository

import br.com.semesperanca.frontendleads.data.dto.BranchOwnerDto
import br.com.semesperanca.frontendleads.data.dto.CreateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.CreateManagerRequest
import br.com.semesperanca.frontendleads.data.dto.ManagerDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgentDto
import br.com.semesperanca.frontendleads.data.dto.ResetPasswordRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateAgentRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOwnerRequest
import br.com.semesperanca.frontendleads.data.dto.UpdateManagerRequest
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.UserApi
import br.com.semesperanca.frontendleads.domain.repository.UserRepository
import br.com.semesperanca.frontendleads.domain.repository.UserSummary
import br.com.semesperanca.frontendleads.domain.repository.UserType

private fun RealEstateAgentDto.toSummary() =
    UserSummary(
        id = id.orEmpty(),
        name = name.orEmpty(),
        email = email.orEmpty(),
        role = role.orEmpty().ifBlank { "REAL_ESTATE_AGENT" },
        type = UserType.AGENT,
        creci = creci,
        branchOfficeId = branchOfficeId,
        active = active,
        createdAt = createdAt,
    )

private fun ManagerDto.toSummary() =
    UserSummary(
        id = id.orEmpty(),
        name = name.orEmpty(),
        email = email.orEmpty(),
        role = role.orEmpty().ifBlank { "MANAGER" },
        type = UserType.MANAGER,
        branchOfficeId = branchOfficeId,
        active = active,
        createdAt = createdAt,
    )

private fun BranchOwnerDto.toSummary() =
    UserSummary(
        id = id.orEmpty(),
        name = name.orEmpty(),
        email = email.orEmpty(),
        role = role.orEmpty().ifBlank { "ADMIN" },
        type = UserType.BRANCH_OWNER,
        phone = phone,
        realEstateAgencyId = realEstateAgencyId,
        active = active,
        createdAt = createdAt,
    )

class DefaultUserRepository(
    private val api: UserApi,
) : UserRepository {

    override suspend fun listUsers(): ApiResult<List<UserSummary>> {
        val agents = api.listAgents()
        val managers = api.listManagers()
        val owners = api.listBranchOwners()

        if (agents is ApiResult.Error) return agents
        if (managers is ApiResult.Error) return managers
        if (owners is ApiResult.Error) return owners

        val merged = mutableListOf<UserSummary>()
        (agents as ApiResult.Success).data.content.forEach { merged += it.toSummary() }
        (managers as ApiResult.Success).data.content.forEach { merged += it.toSummary() }
        (owners as ApiResult.Success).data.content.forEach { merged += it.toSummary() }

        return ApiResult.Success(merged.sortedBy { it.name.lowercase() })
    }

    override suspend fun createAgent(body: CreateAgentRequest): ApiResult<UserSummary> =
        when (val result = api.createAgent(body)) {
            is ApiResult.Success -> ApiResult.Success(result.data.toSummary())
            is ApiResult.Error -> result
        }

    override suspend fun createManager(body: CreateManagerRequest): ApiResult<UserSummary> =
        when (val result = api.createManager(body)) {
            is ApiResult.Success -> ApiResult.Success(result.data.toSummary())
            is ApiResult.Error -> result
        (managers as ApiResult.Success).data.content.forEach { d ->
            merged += UserSummary(
                id = d.id.orEmpty(),
                name = d.name.orEmpty(),
                email = d.email.orEmpty(),
                role = d.role.orEmpty().ifBlank { "MANAGER" },
                type = UserType.MANAGER,
                branchOfficeId = d.branchOfficeId,
                active = d.active ?: true,
                createdAt = d.createdAt,
            )
        }

    override suspend fun createBranchOwner(body: CreateBranchOwnerRequest): ApiResult<UserSummary> =
        when (val result = api.createBranchOwner(body)) {
            is ApiResult.Success -> ApiResult.Success(result.data.toSummary())
            is ApiResult.Error -> result
        }

    override suspend fun updateAgent(id: String, body: UpdateAgentRequest): ApiResult<UserSummary> =
        when (val result = api.updateAgent(id, body)) {
            is ApiResult.Success -> ApiResult.Success(result.data.toSummary())
            is ApiResult.Error -> result
        }

    override suspend fun updateManager(id: String, body: UpdateManagerRequest): ApiResult<UserSummary> =
        when (val result = api.updateManager(id, body)) {
            is ApiResult.Success -> ApiResult.Success(result.data.toSummary())
            is ApiResult.Error -> result
        }

    override suspend fun updateBranchOwner(id: String, body: UpdateBranchOwnerRequest): ApiResult<UserSummary> =
        when (val result = api.updateBranchOwner(id, body)) {
            is ApiResult.Success -> ApiResult.Success(result.data.toSummary())
            is ApiResult.Error -> result
    override suspend fun createManager(body: CreateManagerRequest): ApiResult<UserSummary> =
        when (val r = api.createManager(body)) {
            is ApiResult.Success -> ApiResult.Success(
                UserSummary(
                    id = r.data.id.orEmpty(),
                    name = r.data.name.orEmpty(),
                    email = r.data.email.orEmpty(),
                    role = r.data.role.orEmpty().ifBlank { "MANAGER" },
                    type = UserType.MANAGER,
                    branchOfficeId = r.data.branchOfficeId,
                    active = r.data.active ?: true,
                    createdAt = r.data.createdAt,
                )
            )
            is ApiResult.Error -> r
        }

    override suspend fun toggleActiveUser(id: String, type: UserType): ApiResult<Unit> =
        when (type) {
            UserType.AGENT -> api.toggleActiveAgent(id)
            UserType.MANAGER -> api.toggleActiveManager(id)
            UserType.BRANCH_OWNER -> api.toggleActiveBranchOwner(id)
        }

    override suspend fun deleteUser(id: String, type: UserType): ApiResult<Unit> =
        when (type) {
            UserType.AGENT -> api.deleteAgent(id)
            UserType.MANAGER -> api.deleteManager(id)
            UserType.BRANCH_OWNER -> api.deleteBranchOwner(id)
        }

    override suspend fun resetPassword(
        id: String,
        type: UserType,
        body: ResetPasswordRequest,
    ): ApiResult<Unit> =
        when (type) {
            UserType.AGENT -> api.resetPasswordAgent(id, body)
            UserType.MANAGER -> api.resetPasswordManager(id, body)
            UserType.BRANCH_OWNER ->
                ApiResult.Error("Responsável não possui redefinição de senha pelo administrador")
        }
}
