package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.core.common.Messages.INVALID_CREDENTIALS
import com.diadsimulation.auth.core.common.Messages.USER_NOT_ACTIVE
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserRole.CANDIDATE
import com.diadsimulation.auth.core.domain.enums.UserStatus
import com.diadsimulation.auth.core.domain.enums.UserStatus.ACTIVE
import com.diadsimulation.auth.core.domain.enums.UserStatus.BLOCKED
import com.diadsimulation.auth.core.domain.enums.UserStatus.INACTIVE
import com.diadsimulation.auth.core.domain.model.AuthenticationTokens
import com.diadsimulation.auth.core.domain.model.RefreshToken
import com.diadsimulation.auth.core.domain.model.User
import com.diadsimulation.auth.core.port.output.PasswordEncoderOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import com.diadsimulation.auth.core.port.output.TokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.UserRepositoryOutputPort
import io.mockk.Called
import io.mockk.every
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.security.authentication.BadCredentialsException
import java.time.Duration
import java.util.UUID

@ExtendWith(MockKExtension::class)
class AuthenticateUserUseCaseImplementationTest {
    @MockK
    private lateinit var userRepositoryOutputPort: UserRepositoryOutputPort

    @MockK
    private lateinit var passwordEncoderOutputPort: PasswordEncoderOutputPort

    @MockK
    private lateinit var tokenGeneratorOutputPort: TokenGeneratorOutputPort

    @MockK
    private lateinit var refreshTokenGeneratorOutputPort: RefreshTokenGeneratorOutputPort

    @MockK
    private lateinit var refreshTokenRepositoryOutputPort: RefreshTokenRepositoryOutputPort

    private lateinit var authenticateUserUseCaseImplementation:
        AuthenticateUserUseCaseImplementation

    @BeforeEach
    fun setUp() {
        authenticateUserUseCaseImplementation =
            AuthenticateUserUseCaseImplementation(
                userRepositoryOutputPort,
                passwordEncoderOutputPort,
                tokenGeneratorOutputPort,
                refreshTokenGeneratorOutputPort,
                refreshTokenRepositoryOutputPort,
                REFRESH_TOKEN_EXPIRATION_MS,
            )
    }

    private fun user(
        status: UserStatus = ACTIVE,
        role: UserRole = CANDIDATE,
    ): User {
        val mockedUser = mockk<User>()
        val userId = UUID.randomUUID()

        every { mockedUser.userId } returns userId
        every { mockedUser.passwordHash } returns PASSWORD_HASH
        every { mockedUser.status } returns status
        every { mockedUser.role } returns role

        return mockedUser
    }

    private fun mockUserFound(user: User) {
        every {
            userRepositoryOutputPort.findByEmail(EMAIL)
        } returns user
    }

    private fun mockPasswordMatches(matches: Boolean) {
        every {
            passwordEncoderOutputPort.matches(PASSWORD, PASSWORD_HASH)
        } returns matches
    }

    private fun mockTokenGeneration(user: User) {
        val userId = user.userId
        val role = user.role.name

        every {
            tokenGeneratorOutputPort.generate(userId, role)
        } returns ACCESS_TOKEN

        every {
            refreshTokenGeneratorOutputPort.generate()
        } returns REFRESH_TOKEN

        every {
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
        } returns REFRESH_TOKEN_HASH

        every {
            refreshTokenRepositoryOutputPort.save(any())
        } answers {
            firstArg<RefreshToken>()
        }
    }

    private fun assertAuthenticationTokens(result: AuthenticationTokens) {
        assertEquals(ACCESS_TOKEN, result.accessToken)
        assertEquals(REFRESH_TOKEN, result.refreshToken)
    }

    private fun verifyRefreshTokenGeneration(user: User) {
        val refreshTokenSlot = slot<RefreshToken>()

        verify(exactly = 1) {
            refreshTokenGeneratorOutputPort.generate()
            refreshTokenGeneratorOutputPort.hash(REFRESH_TOKEN)
            refreshTokenRepositoryOutputPort.save(capture(refreshTokenSlot))
        }

        val savedToken = refreshTokenSlot.captured

        assertEquals(user.userId, savedToken.userId)
        assertEquals(REFRESH_TOKEN_HASH, savedToken.tokenHash)
        assertNull(savedToken.revokedAt)

        assertEquals(
            REFRESH_TOKEN_EXPIRATION_MS,
            Duration
                .between(
                    savedToken.createdAt,
                    savedToken.expiresAt,
                ).toMillis(),
        )
    }

    private fun verifyTokensNotGenerated() {
        verify {
            tokenGeneratorOutputPort wasNot Called
            refreshTokenGeneratorOutputPort wasNot Called
            refreshTokenRepositoryOutputPort wasNot Called
        }
    }

    @ParameterizedTest
    @EnumSource(UserRole::class)
    fun `should authenticate active user successfully`(role: UserRole) {
        val user = user(role = role)

        val userId = user.userId
        val roleName = user.role.name

        mockUserFound(user)
        mockPasswordMatches(true)
        mockTokenGeneration(user)

        val result =
            authenticateUserUseCaseImplementation.execute(
                email = EMAIL,
                password = PASSWORD,
                login = LOGIN,
            )

        assertAuthenticationTokens(result)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByEmail(EMAIL)
            passwordEncoderOutputPort.matches(PASSWORD, PASSWORD_HASH)
            tokenGeneratorOutputPort.generate(userId, roleName)
        }

        verify(exactly = 0) {
            userRepositoryOutputPort.findByLogin(any())
        }

        verifyRefreshTokenGeneration(user)
    }

    @Test
    fun `should throw bad credentials when user does not exist`() {
        every {
            userRepositoryOutputPort.findByEmail(EMAIL)
        } returns null

        val exception =
            assertThrows<BadCredentialsException> {
                authenticateUserUseCaseImplementation.execute(
                    email = EMAIL,
                    password = PASSWORD,
                    login = LOGIN,
                )
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByEmail(EMAIL)
        }

        verify {
            passwordEncoderOutputPort wasNot Called
        }

        verifyTokensNotGenerated()
    }

    @Test
    fun `should throw bad credentials when password does not match`() {
        val user = user()

        mockUserFound(user)
        mockPasswordMatches(false)

        val exception =
            assertThrows<BadCredentialsException> {
                authenticateUserUseCaseImplementation.execute(
                    email = EMAIL,
                    password = PASSWORD,
                    login = LOGIN,
                )
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByEmail(EMAIL)
            passwordEncoderOutputPort.matches(PASSWORD, PASSWORD_HASH)
        }

        verifyTokensNotGenerated()
    }

    @ParameterizedTest
    @MethodSource("inactiveStatuses")
    fun `should throw exception when user is not active`(status: UserStatus) {
        val user = user(status = status)

        mockUserFound(user)
        mockPasswordMatches(true)

        val exception =
            assertThrows<IllegalStateException> {
                authenticateUserUseCaseImplementation.execute(
                    email = EMAIL,
                    password = PASSWORD,
                    login = LOGIN,
                )
            }

        assertEquals(USER_NOT_ACTIVE, exception.message)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByEmail(EMAIL)
            passwordEncoderOutputPort.matches(PASSWORD, PASSWORD_HASH)
        }

        verifyTokensNotGenerated()
    }

    @Test
    fun `should authenticate user by login successfully`() {
        val user = user(role = CANDIDATE)

        val userId = user.userId
        val roleName = user.role.name

        every {
            userRepositoryOutputPort.findByLogin(LOGIN)
        } returns user

        mockPasswordMatches(true)
        mockTokenGeneration(user)

        val result =
            authenticateUserUseCaseImplementation.execute(
                email = null,
                login = LOGIN,
                password = PASSWORD,
            )

        assertAuthenticationTokens(result)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByLogin(LOGIN)
            passwordEncoderOutputPort.matches(PASSWORD, PASSWORD_HASH)
            tokenGeneratorOutputPort.generate(userId, roleName)
        }

        verify(exactly = 0) {
            userRepositoryOutputPort.findByEmail(any())
        }

        verifyRefreshTokenGeneration(user)
    }

    @Test
    fun `should throw bad credentials when login does not exist`() {
        every {
            userRepositoryOutputPort.findByLogin(LOGIN)
        } returns null

        val exception =
            assertThrows<BadCredentialsException> {
                authenticateUserUseCaseImplementation.execute(
                    email = null,
                    login = LOGIN,
                    password = PASSWORD,
                )
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByLogin(LOGIN)
        }

        verify {
            passwordEncoderOutputPort wasNot Called
        }

        verifyTokensNotGenerated()
    }

    @Test
    fun `should throw bad credentials when email and login are null`() {
        val exception =
            assertThrows<BadCredentialsException> {
                authenticateUserUseCaseImplementation.execute(
                    email = null,
                    login = null,
                    password = PASSWORD,
                )
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify {
            userRepositoryOutputPort wasNot Called
            passwordEncoderOutputPort wasNot Called
        }

        verifyTokensNotGenerated()
    }

    @Test
    fun `should authenticate by login when email is blank`() {
        val user = user(role = CANDIDATE)

        val userId = user.userId
        val roleName = user.role.name

        every {
            userRepositoryOutputPort.findByLogin(LOGIN)
        } returns user

        mockPasswordMatches(true)
        mockTokenGeneration(user)

        val result =
            authenticateUserUseCaseImplementation.execute(
                email = "",
                login = LOGIN,
                password = PASSWORD,
            )

        assertAuthenticationTokens(result)

        verify(exactly = 1) {
            userRepositoryOutputPort.findByLogin(LOGIN)
            passwordEncoderOutputPort.matches(PASSWORD, PASSWORD_HASH)
            tokenGeneratorOutputPort.generate(userId, roleName)
        }

        verify(exactly = 0) {
            userRepositoryOutputPort.findByEmail(any())
        }

        verifyRefreshTokenGeneration(user)
    }

    @Test
    fun `should throw bad credentials when login is blank and email is null`() {
        val exception =
            assertThrows<BadCredentialsException> {
                authenticateUserUseCaseImplementation.execute(
                    email = null,
                    login = "",
                    password = PASSWORD,
                )
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify {
            userRepositoryOutputPort wasNot Called
            passwordEncoderOutputPort wasNot Called
        }

        verifyTokensNotGenerated()
    }

    @Test
    fun `should throw bad credentials when email and login are blank`() {
        val exception =
            assertThrows<BadCredentialsException> {
                authenticateUserUseCaseImplementation.execute(
                    email = "",
                    login = "",
                    password = PASSWORD,
                )
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify {
            userRepositoryOutputPort wasNot Called
            passwordEncoderOutputPort wasNot Called
        }

        verifyTokensNotGenerated()
    }

    companion object {
        private const val EMAIL = "teste@email.com"
        private const val PASSWORD = "Diad@123456"
        private const val LOGIN = "dio123"
        private const val PASSWORD_HASH = "encoded-password"
        private const val ACCESS_TOKEN = "generated-jwt-token"
        private const val REFRESH_TOKEN = "generated-refresh-token"
        private const val REFRESH_TOKEN_HASH = "hashed-refresh-token"
        private const val REFRESH_TOKEN_EXPIRATION_MS = 604800000L

        @JvmStatic
        fun inactiveStatuses() =
            listOf(
                INACTIVE,
                BLOCKED,
            )
    }
}
