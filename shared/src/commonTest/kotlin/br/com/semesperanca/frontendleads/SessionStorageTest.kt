package br.com.semesperanca.frontendleads

import br.com.semesperanca.frontendleads.data.storage.KeyValueStore
import br.com.semesperanca.frontendleads.data.storage.SessionStorage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class SessionStorageTest {
    private class FakeStore : KeyValueStore {
        private val values = mutableMapOf<String, String>()

        override fun get(key: String): String? = values[key]

        override fun set(key: String, value: String) {
            values[key] = value
        }

        override fun remove(key: String) {
            values.remove(key)
        }
    }

    @Test
    fun `current user is read from jwt payload`() {
        val payload = "eyJzdWIiOiJhMWIyYzNkNCIsInJvbGUiOiJSRUFMX0VTVEFURV9BR0VOVCIsImVtYWlsIjoiY29ycmV0b3JAdGVzdGUuY29tIiwiaWF0IjoxLCJleHAiOjQxMDI0NDQ4MDB9"
        val storage = SessionStorage(FakeStore())
        storage.token = "header.$payload.signature"

        val user = storage.currentUser()

        assertEquals("a1b2c3d4", user?.id)
        assertEquals("REAL_ESTATE_AGENT", user?.role)
        assertEquals("corretor@teste.com", user?.email)
    }

    @Test
    fun `current user is null without token`() {
        assertNull(SessionStorage(FakeStore()).currentUser())
    }
}
