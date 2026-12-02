package br.com.semesperanca.frontendleads.data.remote

import br.com.semesperanca.frontendleads.data.dto.ManagerDto
import br.com.semesperanca.frontendleads.data.dto.SpringPageDto
import io.ktor.client.request.parameter

class ManagerApi(private val client: ApiClient) {

    suspend fun getManagers(): ApiResult<List<ManagerDto>> =
        when (
            val page = client.get<SpringPageDto<ManagerDto>>("/managers") {
                parameter("size", 200)
            }
        ) {
            is ApiResult.Success -> ApiResult.Success(page.data.content)
            is ApiResult.Error -> page
        }
}
