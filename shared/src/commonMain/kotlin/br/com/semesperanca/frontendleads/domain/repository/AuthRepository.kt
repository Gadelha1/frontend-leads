package br.com.semesperanca.frontendleads.domain.repository

import br.com.semesperanca.frontendleads.data.dto.ChangePasswordRequest
import br.com.semesperanca.frontendleads.data.dto.RegisterRequest
import br.com.semesperanca.frontendleads.data.remote.ApiResult

interface AuthRepository {
    suspend fun login(email: String, password: String): ApiResult<Unit>

    suspend fun register(request: RegisterRequest): ApiResult<Unit>

    suspend fun changePassword(request: ChangePasswordRequest): ApiResult<Unit>

    fun isLoggedIn(): Boolean

    fun logout()
}
