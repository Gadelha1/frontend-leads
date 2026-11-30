package br.com.semesperanca.frontendleads.domain.repository

import br.com.semesperanca.frontendleads.data.dto.BranchOfficeDto
import br.com.semesperanca.frontendleads.data.dto.CreateBranchOfficeRequestDto
import br.com.semesperanca.frontendleads.data.dto.UpdateBranchOfficeRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult

interface BranchOfficeRepository {
    suspend fun findAll(): ApiResult<List<BranchOfficeDto>>

    suspend fun findById(id: String): ApiResult<BranchOfficeDto>

    suspend fun search(name: String): ApiResult<List<BranchOfficeDto>>

    suspend fun create(request: CreateBranchOfficeRequestDto): ApiResult<BranchOfficeDto>

    suspend fun update(
        id: String,
        request: UpdateBranchOfficeRequestDto,
    ): ApiResult<BranchOfficeDto>

    suspend fun toggleActive(id: String): ApiResult<Unit>

    suspend fun delete(id: String): ApiResult<Unit>
}
