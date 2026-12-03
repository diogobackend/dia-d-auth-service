package com.diadsimulation.auth.core.port.output

import com.diadsimulation.auth.core.domain.model.RefreshToken
import java.time.OffsetDateTime
import java.util.UUID

interface RefreshTokenRepositoryOutputPort {
    fun save(refreshToken: RefreshToken): RefreshToken

    fun findByTokenHash(tokenHash: String): RefreshToken?

    fun revoke(
        refreshTokenId: UUID,
        revokedAt: OffsetDateTime,
    ): Boolean

    fun revokeAllByUserId(
        userId: UUID,
        revokedAt: OffsetDateTime,
    )
}
