package br.com.semesperanca.frontendleads.data.storage

import br.com.semesperanca.frontendleads.data.dto.SessionUser
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.time.Clock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

class SessionStorage(
    private val store: KeyValueStore,
) {
    private val tokenKey = "auth_token"

    var token: String?
        get() {
            val jwt = store.get(tokenKey) ?: return null
            if (isTokenExpired(jwt)) {
                store.remove(tokenKey)
                return null
            }
            return jwt
        }
        set(value) {
            if (value.isNullOrBlank()) store.remove(tokenKey) else store.set(tokenKey, value)
        }

    val isLoggedIn: Boolean
        get() = token != null

    @OptIn(ExperimentalEncodingApi::class)
    private fun isTokenExpired(jwt: String): Boolean {
        val payload = jwt.substringAfter('.', "").substringBefore('.')
        if (payload.isBlank()) return true

        return runCatching {
            val decoded =
                Base64.UrlSafe
                    .withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
                    .decode(payload)
                    .decodeToString()
            val claims = Json.parseToJsonElement(decoded).jsonObject
            val exp = claims["exp"]?.jsonPrimitive?.longOrNull ?: return@runCatching false
            Clock.System.now().epochSeconds >= exp
        }.getOrDefault(true)
    }

    @OptIn(ExperimentalEncodingApi::class)
    fun currentUser(): SessionUser? {
        val jwt = token ?: return null
        val payload = jwt.substringAfter('.', "").substringBefore('.')
        if (payload.isBlank()) return null

        return runCatching {
            val decoded =
                Base64.UrlSafe
                    .withPadding(Base64.PaddingOption.PRESENT_OPTIONAL)
                    .decode(payload)
                    .decodeToString()
            val claims = Json.parseToJsonElement(decoded).jsonObject
            SessionUser(
                id = claims["sub"]?.jsonPrimitive?.contentOrNull,
                role = claims["role"]?.jsonPrimitive?.contentOrNull,
                email = claims["email"]?.jsonPrimitive?.contentOrNull,
            )
        }.getOrNull()
    }

    fun clear() {
        store.remove(tokenKey)
    }
}
