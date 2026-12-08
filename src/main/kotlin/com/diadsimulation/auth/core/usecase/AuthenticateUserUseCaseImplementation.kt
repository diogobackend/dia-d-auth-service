package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.core.common.Messages.INVALID_CREDENTIALS
import com.diadsimulation.auth.core.common.Messages.USER_NOT_ACTIVE
import com.diadsimulation.auth.core.domain.model.AuthenticationTokens
import com.diadsimulation.auth.core.domain.model.RefreshToken
import com.diadsimulation.auth.core.port.input.AuthenticateUserInputPort
import com.diadsimulation.auth.core.port.output.PasswordEncoderOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import com.diadsimulation.auth.core.port.output.TokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.UserRepositoryOutputPort
import com.diadsimulation.observability.annotation.LogExecution
import org.springframework.security.authentication.BadCredentialsException
import java.time.OffsetDateTime
import java.util.UUID

@LogExecution
open class AuthenticateUserUseCaseImplementation(
    private val userRepositoryOutputPort: UserRepositoryOutputPort,
    private val passwordEncoderOutputPort: PasswordEncoderOutputPort,
    private val tokenGeneratorOutputPort: TokenGeneratorOutputPort,
    private val refreshTokenGeneratorOutputPort: RefreshTokenGeneratorOutputPort,
    private val refreshTokenRepositoryOutputPort: RefreshTokenRepositoryOutputPort,
    private val refreshTokenExpirationMs: Long,
) : AuthenticateUserInputPort {
    override fun execute(
        email: String?,
        login: String?,
        password: String,
    ): AuthenticationTokens {
        val user =
            when {
                !email.isNullOrBlank() -> userRepositoryOutputPort.findByEmail(email)
                !login.isNullOrBlank() -> userRepositoryOutputPort.findByLogin(login)
                else -> null
            } ?: throw BadCredentialsException(INVALID_CREDENTIALS)

        if (!passwordEncoderOutputPort.matches(password, user.passwordHash)) {
            throw BadCredentialsException(INVALID_CREDENTIALS)
        }

        if (user.status.name != ACTIVE_STATUS) {
            throw IllegalStateException(USER_NOT_ACTIVE)
        }

        val accessToken =
            tokenGeneratorOutputPort.generate(
                userId = user.userId,
                role = user.role.name,
            )

        val refreshToken = refreshTokenGeneratorOutputPort.generate()
        val now = OffsetDateTime.now()

        refreshTokenRepositoryOutputPort.save(
            RefreshToken(
                refreshTokenId = UUID.randomUUID(),
                userId = user.userId,
                tokenHash = refreshTokenGeneratorOutputPort.hash(refreshToken),
                expiresAt = now.plusNanos(refreshTokenExpirationMs * 1_000_000),
                createdAt = now,
            ),
        )

        return AuthenticationTokens(
            accessToken = accessToken,
            refreshToken = refreshToken,
        )
    }

    private companion object {
        const val ACTIVE_STATUS = "ACTIVE"
    }
}
