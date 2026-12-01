package br.com.semesperanca.frontendleads.data.remote

import br.com.semesperanca.frontendleads.data.dto.ChangePasswordRequest
import br.com.semesperanca.frontendleads.data.dto.LoginRequest
import br.com.semesperanca.frontendleads.data.dto.LoginResponse
import br.com.semesperanca.frontendleads.data.dto.RegisterRequest

class AuthApi(
    private val client: ApiClient,
) {
    suspend fun login(email: String, password: String): ApiResult<LoginResponse> =
        client.post("/login", LoginRequest(email = email, password = password), authenticated = false)

    suspend fun register(request: RegisterRequest): ApiResult<LoginResponse> =
        client.post("/register", request, authenticated = false)

    suspend fun changePassword(request: ChangePasswordRequest): ApiResult<Unit> =
        client.patch("/change-password", request)
}
