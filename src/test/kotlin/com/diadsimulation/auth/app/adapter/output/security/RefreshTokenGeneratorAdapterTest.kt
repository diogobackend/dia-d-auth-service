package com.diadsimulation.auth.app.adapter.output.security

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.util.Base64

class RefreshTokenGeneratorAdapterTest {
    private val adapter = RefreshTokenGeneratorAdapter()

    @Test
    fun `should generate refresh token successfully`() {
        val token = adapter.generate()

        assertTrue(token.isNotBlank())
        assertEquals(TOKEN_LENGTH, token.length)
        assertTrue(token.matches(URL_SAFE_PATTERN))
        assertFalse(token.contains(PADDING))
    }

    @Test
    fun `should generate token with expected byte size`() {
        val token = adapter.generate()
        val decodedToken = Base64.getUrlDecoder().decode(token)

        assertEquals(TOKEN_SIZE, decodedToken.size)
    }

    @Test
    fun `should generate different refresh tokens`() {
        val firstToken = adapter.generate()
        val secondToken = adapter.generate()

        assertNotEquals(firstToken, secondToken)
    }

    @Test
    fun `should generate unique refresh tokens`() {
        val tokens = List(TOKEN_COUNT) { adapter.generate() }

        assertEquals(TOKEN_COUNT, tokens.toSet().size)
    }

    @Test
    fun `should hash refresh token successfully`() {
        val hash = adapter.hash(TOKEN)

        assertTrue(hash.isNotBlank())
        assertEquals(TOKEN_LENGTH, hash.length)
        assertTrue(hash.matches(URL_SAFE_PATTERN))
        assertFalse(hash.contains(PADDING))
        assertNotEquals(TOKEN, hash)
    }

    @Test
    fun `should generate expected SHA256 hash`() {
        val hash = adapter.hash(KNOWN_TOKEN)

        assertEquals(EXPECTED_HASH, hash)
    }

    @Test
    fun `should generate hash with expected byte size`() {
        val hash = adapter.hash(TOKEN)
        val decodedHash = Base64.getUrlDecoder().decode(hash)

        assertEquals(TOKEN_SIZE, decodedHash.size)
    }

    @ParameterizedTest
    @MethodSource(TOKENS_SOURCE)
    fun `should generate same hash for same token`(token: String) {
        val firstHash = adapter.hash(token)
        val secondHash = adapter.hash(token)

        assertEquals(firstHash, secondHash)
    }

    @Test
    fun `should generate different hashes for different tokens`() {
        val firstHash = adapter.hash(TOKEN)
        val secondHash = adapter.hash(ANOTHER_TOKEN)

        assertNotEquals(firstHash, secondHash)
    }

    companion object {
        private const val TOKEN = "valid-refresh-token"
        private const val ANOTHER_TOKEN = "another-refresh-token"

        private const val KNOWN_TOKEN = "abc"
        private const val EXPECTED_HASH =
            "ungWv48Bz-pBQUDeXa4iI7ADYaOWF3qctBD_YfIAFa0"

        private const val EMPTY = ""
        private const val BLANK = "   "
        private const val SPECIAL_CHARACTERS = "@#$%&*"
        private const val UNICODE_TOKEN = "autenticação"

        private const val TOKEN_SIZE = 32
        private const val TOKEN_LENGTH = 43
        private const val TOKEN_COUNT = 100

        private const val PADDING = "="
        private const val TOKENS_SOURCE = "tokens"

        private val URL_SAFE_PATTERN = Regex("^[A-Za-z0-9_-]+$")

        @JvmStatic
        fun tokens() =
            listOf(
                TOKEN,
                ANOTHER_TOKEN,
                KNOWN_TOKEN,
                EMPTY,
                BLANK,
                SPECIAL_CHARACTERS,
                UNICODE_TOKEN,
            )
    }
}
