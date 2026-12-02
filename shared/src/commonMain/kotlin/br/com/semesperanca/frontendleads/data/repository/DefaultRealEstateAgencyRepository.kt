package br.com.semesperanca.frontendleads.data.repository

import br.com.semesperanca.frontendleads.data.dto.CreateRealEstateAgencyRequestDto
import br.com.semesperanca.frontendleads.data.dto.RealEstateAgencyDto
import br.com.semesperanca.frontendleads.data.dto.UpdateRealEstateAgencyRequestDto
import br.com.semesperanca.frontendleads.data.remote.ApiResult
import br.com.semesperanca.frontendleads.data.remote.RealEstateAgencyApi
import br.com.semesperanca.frontendleads.domain.repository.RealEstateAgencyRepository

class DefaultRealEstateAgencyRepository(
    private val api: RealEstateAgencyApi,
) : RealEstateAgencyRepository {
    override suspend fun findAll(): ApiResult<List<RealEstateAgencyDto>> = api.findAll()

    override suspend fun findById(id: String): ApiResult<RealEstateAgencyDto> = api.findById(id)

    override suspend fun search(name: String): ApiResult<List<RealEstateAgencyDto>> = api.search(name)

    override suspend fun create(request: CreateRealEstateAgencyRequestDto): ApiResult<RealEstateAgencyDto> = api.create(request)

    override suspend fun update(
        id: String,
        request: UpdateRealEstateAgencyRequestDto,
    ): ApiResult<RealEstateAgencyDto> = api.update(id, request)

    override suspend fun delete(id: String): ApiResult<Unit> = api.delete(id)
}
