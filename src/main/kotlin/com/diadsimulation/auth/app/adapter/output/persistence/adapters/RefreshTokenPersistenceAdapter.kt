package com.diadsimulation.auth.app.adapter.output.persistence.adapters

import com.diadsimulation.auth.app.adapter.output.persistence.mappers.RefreshTokenMapper
import com.diadsimulation.auth.app.adapter.output.persistence.repositories.RefreshTokenJpaRepository
import com.diadsimulation.auth.core.domain.model.RefreshToken
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.OffsetDateTime
import java.util.UUID

@Component
class RefreshTokenPersistenceAdapter(
    private val refreshTokenJpaRepository: RefreshTokenJpaRepository,
) : RefreshTokenRepositoryOutputPort {
    override fun save(refreshToken: RefreshToken): RefreshToken =
        refreshTokenJpaRepository
            .save(RefreshTokenMapper.toEntity(refreshToken))
            .let(RefreshTokenMapper::toDomain)

    override fun findByTokenHash(tokenHash: String): RefreshToken? =
        refreshTokenJpaRepository
            .findByTokenHash(tokenHash)
            ?.let(RefreshTokenMapper::toDomain)

    @Transactional
    override fun revoke(
        refreshTokenId: UUID,
        revokedAt: OffsetDateTime,
    ): Boolean =
        refreshTokenJpaRepository.revoke(
            refreshTokenId,
            revokedAt,
        ) > 0

    @Transactional
    override fun revokeAllByUserId(
        userId: UUID,
        revokedAt: OffsetDateTime,
    ) {
        refreshTokenJpaRepository.revokeAllByUserId(
            userId,
            revokedAt,
        )
    }
}
