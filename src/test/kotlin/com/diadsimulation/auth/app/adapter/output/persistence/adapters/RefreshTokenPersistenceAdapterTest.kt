package com.diadsimulation.auth.app.adapter.output.persistence.adapters

import com.diadsimulation.auth.app.adapter.output.persistence.entities.RefreshTokenEntity
import com.diadsimulation.auth.app.adapter.output.persistence.repositories.RefreshTokenJpaRepository
import com.diadsimulation.auth.builders.buildRefreshToken
import com.diadsimulation.auth.builders.buildRefreshTokenEntity
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import java.time.OffsetDateTime
import java.util.UUID

@ExtendWith(MockKExtension::class)
class RefreshTokenPersistenceAdapterTest {
    @MockK
    private lateinit var refreshTokenJpaRepository: RefreshTokenJpaRepository

    @InjectMockKs
    private lateinit var adapter: RefreshTokenPersistenceAdapter

    @Test
    fun `should save refresh token successfully`() {
        val refreshToken = buildRefreshToken()

        val entity =
            buildRefreshTokenEntity(
                refreshTokenId = refreshToken.refreshTokenId,
                userId = refreshToken.userId,
                tokenHash = refreshToken.tokenHash,
                expiresAt = refreshToken.expiresAt,
                revokedAt = refreshToken.revokedAt,
                createdAt = refreshToken.createdAt,
            )

        val entitySlot = slot<RefreshTokenEntity>()

        every {
            refreshTokenJpaRepository.save(capture(entitySlot))
        } returns entity

        val result = adapter.save(refreshToken)

        assertEquals(refreshToken, result)

        val capturedEntity = entitySlot.captured

        assertEquals(refreshToken.refreshTokenId, capturedEntity.refreshTokenId)
        assertEquals(refreshToken.userId, capturedEntity.userId)
        assertEquals(refreshToken.tokenHash, capturedEntity.tokenHash)
        assertEquals(refreshToken.expiresAt, capturedEntity.expiresAt)
        assertEquals(refreshToken.revokedAt, capturedEntity.revokedAt)
        assertEquals(refreshToken.createdAt, capturedEntity.createdAt)

        verify(exactly = 1) {
            refreshTokenJpaRepository.save(any<RefreshTokenEntity>())
        }
    }

    @Test
    fun `should find refresh token by hash successfully`() {
        val entity =
            buildRefreshTokenEntity(
                tokenHash = TOKEN_HASH,
            )

        every {
            refreshTokenJpaRepository.findByTokenHash(TOKEN_HASH)
        } returns entity

        val result = requireNotNull(adapter.findByTokenHash(TOKEN_HASH))

        assertEquals(entity.refreshTokenId, result.refreshTokenId)
        assertEquals(entity.userId, result.userId)
        assertEquals(entity.tokenHash, result.tokenHash)
        assertEquals(entity.expiresAt, result.expiresAt)
        assertEquals(entity.revokedAt, result.revokedAt)
        assertEquals(entity.createdAt, result.createdAt)

        verify(exactly = 1) {
            refreshTokenJpaRepository.findByTokenHash(TOKEN_HASH)
        }
    }

    @Test
    fun `should return null when refresh token is not found`() {
        every {
            refreshTokenJpaRepository.findByTokenHash(TOKEN_HASH)
        } returns null

        val result = adapter.findByTokenHash(TOKEN_HASH)

        assertNull(result)

        verify(exactly = 1) {
            refreshTokenJpaRepository.findByTokenHash(TOKEN_HASH)
        }
    }

    @Test
    fun `should revoke refresh token successfully`() {
        every {
            refreshTokenJpaRepository.revoke(
                REFRESH_TOKEN_ID,
                REVOKED_AT,
            )
        } returns UPDATED_ROWS

        val result =
            adapter.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = REVOKED_AT,
            )

        assertTrue(result)

        verify(exactly = 1) {
            refreshTokenJpaRepository.revoke(
                REFRESH_TOKEN_ID,
                REVOKED_AT,
            )
        }
    }

    @Test
    fun `should return false when refresh token is not revoked`() {
        every {
            refreshTokenJpaRepository.revoke(
                REFRESH_TOKEN_ID,
                REVOKED_AT,
            )
        } returns NO_UPDATED_ROWS

        val result =
            adapter.revoke(
                refreshTokenId = REFRESH_TOKEN_ID,
                revokedAt = REVOKED_AT,
            )

        assertFalse(result)

        verify(exactly = 1) {
            refreshTokenJpaRepository.revoke(
                REFRESH_TOKEN_ID,
                REVOKED_AT,
            )
        }
    }

    @Test
    fun `should revoke all refresh tokens by user id successfully`() {
        every {
            refreshTokenJpaRepository.revokeAllByUserId(
                USER_ID,
                REVOKED_AT,
            )
        } returns MULTIPLE_UPDATED_ROWS

        adapter.revokeAllByUserId(
            userId = USER_ID,
            revokedAt = REVOKED_AT,
        )

        verify(exactly = 1) {
            refreshTokenJpaRepository.revokeAllByUserId(
                USER_ID,
                REVOKED_AT,
            )
        }
    }

    companion object {
        private val REFRESH_TOKEN_ID = UUID.randomUUID()
        private val USER_ID = UUID.randomUUID()
        private val REVOKED_AT = OffsetDateTime.now()

        private const val TOKEN_HASH = "valid-refresh-token-hash"

        private const val UPDATED_ROWS = 1
        private const val NO_UPDATED_ROWS = 0
        private const val MULTIPLE_UPDATED_ROWS = 3
    }
}
