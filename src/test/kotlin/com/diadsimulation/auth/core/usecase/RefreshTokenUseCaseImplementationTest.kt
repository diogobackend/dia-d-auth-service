package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.builders.buildRefreshToken
import com.diadsimulation.auth.builders.buildUser
import com.diadsimulation.auth.core.common.Messages.INVALID_REFRESH_TOKEN
import com.diadsimulation.auth.core.common.Messages.USER_NOT_ACTIVE
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserStatus
import com.diadsimulation.auth.core.domain.model.RefreshToken
import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import com.diadsimulation.auth.core.port.output.TokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.UserRepositoryOutputPort
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.security.authentication.BadCredentialsException
import java.time.Duration
import java.time.OffsetDateTime
import java.util.UUID

@ExtendWith(MockKExtension::class)
class RefreshTokenUseCaseImplementationTest {
    @MockK
    private lateinit var refreshTokenRepositoryOutputPort: RefreshTokenRepositoryOutputPort

    @MockK
    private lateinit var refreshTokenGeneratorOutputPort: RefreshTokenGeneratorOutputPort

    @MockK
    private lateinit var userRepositoryOutputPort: UserRepositoryOutputPort

    @MockK
    private lateinit var tokenGeneratorOutputPort: TokenGeneratorOutputPort

    private lateinit var useCase: RefreshTokenUseCaseImplementation

    @BeforeEach
    fun setUp() {
        useCase =
            RefreshTokenUseCaseImplementation(
                refreshTokenRepositoryOutputPort = refreshTokenRepositoryOutputPort,
                refreshTokenGeneratorOutputPort = refreshTokenGeneratorOutputPort,
                userRepositoryOutputPort = userRepositoryOutputPort,
                tokenGeneratorOutputPort = tokenGeneratorOutputPort,
                refreshTokenExpirationMs = REFRESH_TOKEN_EXPIRATION_MS,
            )
    }

    @ParameterizedTest
    @MethodSource(VALID_ROLES_SOURCE)
    fun `should refresh authentication tokens successfully`(role: UserRole) {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                userId = USER_ID,
                tokenHash = TOKEN_HASH,
                expiresAt = EXPIRES_AT,
                createdAt = CREATED_AT,
            )

        val user =
            buildUser(
                userId = USER_ID,
                role = role,
                status = UserStatus.ACTIVE,
            )

        val tokenSlot = slot<RefreshToken>()
        val revokedAtSlot = slot<OffsetDateTime>()

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        every {
            userRepositoryOutputPort.findById(USER_ID)
        } returns user

        every {
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = capture(revokedAtSlot),
            )
        } returns true

        every {
            tokenGeneratorOutputPort.generate(
                userId = USER_ID,
                role = role.name,
            )
        } returns NEW_ACCESS_TOKEN

        every {
            refreshTokenGeneratorOutputPort.generate()
        } returns NEW_REFRESH_TOKEN

        every {
            refreshTokenGeneratorOutputPort.hash(NEW_REFRESH_TOKEN)
        } returns NEW_TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.save(capture(tokenSlot))
        } answers {
            firstArg<RefreshToken>()
        }

        val result = useCase.execute(REFRESH_TOKEN)

        assertEquals(NEW_ACCESS_TOKEN, result.accessToken)
        assertEquals(NEW_REFRESH_TOKEN, result.refreshToken)

        val savedToken = tokenSlot.captured

        assertNotEquals(REFRESH_TOKEN_ID, savedToken.refreshTokenId)
        assertEquals(USER_ID, savedToken.userId)
        assertEquals(NEW_TOKEN_HASH, savedToken.tokenHash)
        assertEquals(revokedAtSlot.captured, savedToken.createdAt)
        assertNull(savedToken.revokedAt)

        assertEquals(
            REFRESH_TOKEN_EXPIRATION_MS,
            Duration
                .between(
                    savedToken.createdAt,
                    savedToken.expiresAt,
                ).toMillis(),
        )

        verify(exactly = 1) {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
            userRepositoryOutputPort.findById(USER_ID)

            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )

            tokenGeneratorOutputPort.generate(
                userId = USER_ID,
                role = role.name,
            )

            refreshTokenGeneratorOutputPort.generate()
            refreshTokenGeneratorOutputPort.hash(NEW_REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.save(any())
        }
    }

    @Test
    fun `should reject refresh token when not found`() {
        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns null

        assertInvalidRefreshToken()

        verify(exactly = 0) {
            userRepositoryOutputPort.findById(any())
        }

        verifyTokenNotRevoked()
        verifyTokensNotGenerated()
    }

    @ParameterizedTest
    @MethodSource(INVALID_TOKENS_SOURCE)
    fun `should reject expired or revoked refresh token`(currentToken: RefreshToken) {
        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        assertInvalidRefreshToken()

        verify(exactly = 0) {
            userRepositoryOutputPort.findById(any())
        }

        verifyTokenNotRevoked()
        verifyTokensNotGenerated()
    }

    @Test
    fun `should reject refresh token when user is not found`() {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                userId = USER_ID,
                tokenHash = TOKEN_HASH,
                expiresAt = EXPIRES_AT,
                createdAt = CREATED_AT,
            )

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        every {
            userRepositoryOutputPort.findById(USER_ID)
        } returns null

        assertInvalidRefreshToken()

        verify(exactly = 1) {
            userRepositoryOutputPort.findById(USER_ID)
        }

        verifyTokenNotRevoked()
        verifyTokensNotGenerated()
    }

    @ParameterizedTest
    @MethodSource(INVALID_STATUSES_SOURCE)
    fun `should reject refresh token when user is not active`(status: UserStatus) {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                userId = USER_ID,
                tokenHash = TOKEN_HASH,
                expiresAt = EXPIRES_AT,
                createdAt = CREATED_AT,
            )

        val user =
            buildUser(
                userId = USER_ID,
                status = status,
            )

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        every {
            userRepositoryOutputPort.findById(USER_ID)
        } returns user

        val exception =
            assertThrows(IllegalStateException::class.java) {
                useCase.execute(REFRESH_TOKEN)
            }

        assertEquals(USER_NOT_ACTIVE, exception.message)

        verify(exactly = 1) {
            userRepositoryOutputPort.findById(USER_ID)
        }

        verifyTokenNotRevoked()
        verifyTokensNotGenerated()
    }

    @Test
    fun `should reject refresh token when revocation fails`() {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                userId = USER_ID,
                tokenHash = TOKEN_HASH,
                expiresAt = EXPIRES_AT,
                createdAt = CREATED_AT,
            )

        val user =
            buildUser(
                userId = USER_ID,
                status = UserStatus.ACTIVE,
            )

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        every {
            userRepositoryOutputPort.findById(USER_ID)
        } returns user

        every {
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )
        } returns false

        assertInvalidRefreshToken()

        verify(exactly = 1) {
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )
        }

        verifyTokensNotGenerated()
    }

    private fun assertInvalidRefreshToken() {
        val exception =
            assertThrows(BadCredentialsException::class.java) {
                useCase.execute(REFRESH_TOKEN)
            }

        assertEquals(INVALID_REFRESH_TOKEN, exception.message)
    }

    private fun verifyTokenNotRevoked() {
        verify(exactly = 0) {
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = any(),
                revokedAt = any(),
            )
        }
    }

    private fun verifyTokensNotGenerated() {
        verify(exactly = 0) {
            tokenGeneratorOutputPort.generate(any(), any())
            refreshTokenGeneratorOutputPort.generate()
            refreshTokenGeneratorOutputPort.hash(NEW_REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.save(any())
        }
    }

    companion object {
        private val REFRESH_TOKEN_ID = UUID.randomUUID()
        private val USER_ID = UUID.randomUUID()

        private const val REFRESH_TOKEN = "valid-refresh-token"
        private const val TOKEN_HASH = "valid-refresh-token-hash"

        private const val NEW_ACCESS_TOKEN = "new-access-token"
        private const val NEW_REFRESH_TOKEN = "new-refresh-token"
        private const val NEW_TOKEN_HASH = "new-refresh-token-hash"

        private const val REFRESH_TOKEN_EXPIRATION_MS = 604800000L

        private const val VALID_ROLES_SOURCE = "validRoles"
        private const val INVALID_STATUSES_SOURCE = "invalidStatuses"
        private const val INVALID_TOKENS_SOURCE = "invalidTokens"

        private val NOW = OffsetDateTime.now()
        private val CREATED_AT = NOW.minusDays(1)
        private val EXPIRES_AT = NOW.plusDays(6)
        private val EXPIRED_AT = NOW.minusHours(1)
        private val REVOKED_AT = NOW.minusMinutes(30)

        @JvmStatic
        fun validRoles() = UserRole.entries.toList()

        @JvmStatic
        fun invalidStatuses() =
            UserStatus.entries.filter {
                it != UserStatus.ACTIVE
            }

        @JvmStatic
        fun invalidTokens() =
            listOf(
                buildRefreshToken(
                    refreshTokenId = REFRESH_TOKEN_ID,
                    userId = USER_ID,
                    tokenHash = TOKEN_HASH,
                    expiresAt = EXPIRED_AT,
                    createdAt = CREATED_AT,
                ),
                buildRefreshToken(
                    refreshTokenId = REFRESH_TOKEN_ID,
                    userId = USER_ID,
                    tokenHash = TOKEN_HASH,
                    expiresAt = EXPIRES_AT,
                    revokedAt = REVOKED_AT,
                    createdAt = CREATED_AT,
                ),
                buildRefreshToken(
                    refreshTokenId = REFRESH_TOKEN_ID,
                    userId = USER_ID,
                    tokenHash = TOKEN_HASH,
                    expiresAt = EXPIRED_AT,
                    revokedAt = REVOKED_AT,
                    createdAt = CREATED_AT,
                ),
            )
    }
}
