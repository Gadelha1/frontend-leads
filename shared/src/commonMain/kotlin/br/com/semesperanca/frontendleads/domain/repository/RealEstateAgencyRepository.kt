package br.com.semesperanca.frontendleads.domain.repository

import br.com.semesperanca.frontendleads.data.dto.CreateRealEstateAgencyRequestDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateRealEstateAgencyRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult

interface RealEstateAgencyRepository {
    suspend fun findAll(): ApiResult<List<RealEstateAgencyDto>>

    suspend fun findById(id: String): ApiResult<RealEstateAgencyDto>

    suspend fun search(name: String): ApiResult<List<RealEstateAgencyDto>>

    suspend fun create(request: CreateRealEstateAgencyRequestDto): ApiResult<RealEstateAgencyDto>

    suspend fun update(
        id: String,
        request: UpdateRealEstateAgencyRequestDto,
    ): ApiResult<RealEstateAgencyDto>

    suspend fun delete(id: String): ApiResult<Unit>
}
