package com.diadsimulation.auth.app.adapter.output.persistence.mappers

import com.diadsimulation.auth.app.adapter.output.persistence.entities.RefreshTokenEntity
import com.diadsimulation.auth.core.domain.model.RefreshToken

object RefreshTokenMapper {
    fun toEntity(refreshToken: RefreshToken): RefreshTokenEntity =
        RefreshTokenEntity(
            refreshTokenId = refreshToken.refreshTokenId,
            userId = refreshToken.userId,
            tokenHash = refreshToken.tokenHash,
            expiresAt = refreshToken.expiresAt,
            revokedAt = refreshToken.revokedAt,
            createdAt = refreshToken.createdAt,
        )

    fun toDomain(entity: RefreshTokenEntity): RefreshToken =
        RefreshToken(
            refreshTokenId = entity.refreshTokenId,
            userId = entity.userId,
            tokenHash = entity.tokenHash,
            expiresAt = entity.expiresAt,
            revokedAt = entity.revokedAt,
            createdAt = entity.createdAt,
        )
}
