package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.builders.buildRefreshToken
import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.OffsetDateTime
import java.util.UUID

@ExtendWith(MockKExtension::class)
class LogoutUseCaseImplementationTest {
    @MockK
    private lateinit var refreshTokenRepositoryOutputPort: RefreshTokenRepositoryOutputPort

    @MockK
    private lateinit var refreshTokenGeneratorOutputPort: RefreshTokenGeneratorOutputPort

    @InjectMockKs
    private lateinit var useCase: LogoutUseCaseImplementation

    @Test
    fun `should logout successfully`() {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                tokenHash = TOKEN_HASH,
            )

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        every {
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )
        } returns true

        useCase.execute(REFRESH_TOKEN)

        verify(exactly = 1) {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )
        }
    }

    @Test
    fun `should finish logout when refresh token is not found`() {
        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns null

        useCase.execute(REFRESH_TOKEN)

        verify(exactly = 1) {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        }

        verify(exactly = 0) {
            refreshTokenRepositoryOutputPort.revoke(any(), any())
        }
    }

    @Test
    fun `should finish logout when refresh token is already revoked`() {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                tokenHash = TOKEN_HASH,
                revokedAt = REVOKED_AT,
            )

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        useCase.execute(REFRESH_TOKEN)

        verify(exactly = 1) {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        }

        verify(exactly = 0) {
            refreshTokenRepositoryOutputPort.revoke(any(), any())
        }
    }

    @Test
    fun `should finish logout when token was concurrently revoked`() {
        val currentToken =
            buildRefreshToken(
                refreshTokenId = REFRESH_TOKEN_ID,
                tokenHash = TOKEN_HASH,
            )

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
        } returns currentToken

        every {
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )
        } returns false

        useCase.execute(REFRESH_TOKEN)

        verify(exactly = 1) {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.findByTokenHash(TOKEN_HASH)
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = any(),
            )
        }
    }

    companion object {
        private val REFRESH_TOKEN_ID = UUID.randomUUID()
        private val REVOKED_AT = OffsetDateTime.now()

        private const val REFRESH_TOKEN = "valid-refresh-token"
        private const val TOKEN_HASH = "valid-refresh-token-hash"
    }
}
