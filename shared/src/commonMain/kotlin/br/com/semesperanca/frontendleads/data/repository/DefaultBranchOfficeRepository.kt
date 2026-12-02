package br.com.semesperanca.frontendleads.data.repository

import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOfficeRequestDto
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOfficeRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.BranchOfficeApi
import br.com.semesperanca.frontendleads.domain.repository.BranchOfficeRepository

class DefaultBranchOfficeRepository(
    private val api: BranchOfficeApi,
) : BranchOfficeRepository {
    override suspend fun findAll(): ApiResult<List<BranchOfficeDto>> = api.findAll()

    override suspend fun findById(id: String): ApiResult<BranchOfficeDto> = api.findById(id)

    override suspend fun search(name: String): ApiResult<List<BranchOfficeDto>> = api.search(name)

    override suspend fun create(request: CreateBranchOfficeRequestDto): ApiResult<BranchOfficeDto> = api.create(request)

    override suspend fun update(
        id: String,
        request: UpdateBranchOfficeRequestDto,
    ): ApiResult<BranchOfficeDto> = api.update(id, request)

    override suspend fun toggleActive(id: String): ApiResult<Unit> = api.toggleActive(id)

    override suspend fun delete(id: String): ApiResult<Unit> = api.delete(id)
}
