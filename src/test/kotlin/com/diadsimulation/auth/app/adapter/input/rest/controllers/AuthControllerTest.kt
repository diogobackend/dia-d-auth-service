package com.diadsimulation.auth.app.adapter.input.rest.controllers

import com.diadsimulation.auth.builders.buildAuthenticationTokens
import com.diadsimulation.auth.builders.buildLoginRequest
import com.diadsimulation.auth.builders.buildLogoutRequest
import com.diadsimulation.auth.builders.buildRefreshTokenRequest
import com.diadsimulation.auth.core.port.input.AuthenticateUserInputPort
import com.diadsimulation.auth.core.port.input.LogoutInputPort
import com.diadsimulation.auth.core.port.input.RefreshTokenInputPort
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.justRun
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.http.HttpStatus.NO_CONTENT
import org.springframework.http.HttpStatus.OK
import org.springframework.security.authentication.BadCredentialsException

@ExtendWith(MockKExtension::class)
class AuthControllerTest {
    @MockK
    private lateinit var authenticateUserInputPort: AuthenticateUserInputPort

    @MockK
    private lateinit var refreshTokenInputPort: RefreshTokenInputPort

    @MockK
    private lateinit var logoutInputPort: LogoutInputPort

    @InjectMockKs
    private lateinit var controller: AuthController

    @Test
    fun `should authenticate user by email successfully`() {
        val request = buildLoginRequest(email = EMAIL)
        val tokens = buildAuthenticationTokens(ACCESS_TOKEN, REFRESH_TOKEN)

        every {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        } returns tokens

        val response = controller.login(request)

        assertEquals(OK, response.statusCode)

        val body = requireNotNull(response.body)

        assertEquals(ACCESS_TOKEN, body.accessToken)
        assertEquals(REFRESH_TOKEN, body.refreshToken)
        assertEquals(TOKEN_TYPE, body.tokenType)

        verify(exactly = 1) {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        }
    }

    @Test
    fun `should authenticate user by login successfully`() {
        val request = buildLoginRequest(login = LOGIN)
        val tokens = buildAuthenticationTokens(ACCESS_TOKEN, REFRESH_TOKEN)

        every {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        } returns tokens

        val response = controller.login(request)

        assertEquals(OK, response.statusCode)

        val body = requireNotNull(response.body)

        assertEquals(ACCESS_TOKEN, body.accessToken)
        assertEquals(REFRESH_TOKEN, body.refreshToken)
        assertEquals(TOKEN_TYPE, body.tokenType)

        verify(exactly = 1) {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        }
    }

    @Test
    fun `should propagate exception when credentials are invalid`() {
        val request =
            buildLoginRequest(
                email = EMAIL,
                password = INVALID_PASSWORD,
            )

        every {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        } throws BadCredentialsException(INVALID_CREDENTIALS)

        val exception =
            assertThrows(BadCredentialsException::class.java) {
                controller.login(request)
            }

        assertEquals(INVALID_CREDENTIALS, exception.message)

        verify(exactly = 1) {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        }
    }

    @Test
    fun `should propagate exception when user is not active`() {
        val request = buildLoginRequest(email = EMAIL)

        every {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        } throws IllegalStateException(USER_NOT_ACTIVE)

        val exception =
            assertThrows(IllegalStateException::class.java) {
                controller.login(request)
            }

        assertEquals(USER_NOT_ACTIVE, exception.message)

        verify(exactly = 1) {
            authenticateUserInputPort.execute(
                email = request.email,
                login = request.login,
                password = request.password,
            )
        }
    }

    @Test
    fun `should refresh authentication tokens successfully`() {
        val request = buildRefreshTokenRequest(refreshToken = REFRESH_TOKEN)
        val tokens = buildAuthenticationTokens(NEW_ACCESS_TOKEN, NEW_REFRESH_TOKEN)

        every {
            refreshTokenInputPort.execute(request.refreshToken)
        } returns tokens

        val response = controller.refresh(request)

        assertEquals(OK, response.statusCode)

        val body = requireNotNull(response.body)

        assertEquals(NEW_ACCESS_TOKEN, body.accessToken)
        assertEquals(NEW_REFRESH_TOKEN, body.refreshToken)
        assertEquals(TOKEN_TYPE, body.tokenType)

        verify(exactly = 1) {
            refreshTokenInputPort.execute(request.refreshToken)
        }
    }

    @Test
    fun `should propagate exception when refresh token is invalid`() {
        val request = buildRefreshTokenRequest(refreshToken = INVALID_REFRESH_TOKEN)

        every {
            refreshTokenInputPort.execute(request.refreshToken)
        } throws BadCredentialsException(INVALID_REFRESH_TOKEN_MESSAGE)

        val exception =
            assertThrows(BadCredentialsException::class.java) {
                controller.refresh(request)
            }

        assertEquals(INVALID_REFRESH_TOKEN_MESSAGE, exception.message)

        verify(exactly = 1) {
            refreshTokenInputPort.execute(request.refreshToken)
        }
    }

    @Test
    fun `should propagate exception when user is not active during refresh`() {
        val request = buildRefreshTokenRequest(refreshToken = REFRESH_TOKEN)

        every {
            refreshTokenInputPort.execute(request.refreshToken)
        } throws IllegalStateException(USER_NOT_ACTIVE)

        val exception =
            assertThrows(IllegalStateException::class.java) {
                controller.refresh(request)
            }

        assertEquals(USER_NOT_ACTIVE, exception.message)

        verify(exactly = 1) {
            refreshTokenInputPort.execute(request.refreshToken)
        }
    }

    @Test
    fun `should logout successfully`() {
        val request = buildLogoutRequest(refreshToken = REFRESH_TOKEN)

        justRun {
            logoutInputPort.execute(request.refreshToken)
        }

        val response = controller.logout(request)

        assertEquals(NO_CONTENT, response.statusCode)
        assertNull(response.body)

        verify(exactly = 1) {
            logoutInputPort.execute(request.refreshToken)
        }
    }

    companion object {
        private const val EMAIL = "candidate@diadsimulation.com"
        private const val LOGIN = "dio123"

        private const val ACCESS_TOKEN = "valid-access-token"
        private const val REFRESH_TOKEN = "valid-refresh-token"

        private const val NEW_ACCESS_TOKEN = "new-access-token"
        private const val NEW_REFRESH_TOKEN = "new-refresh-token"

        private const val TOKEN_TYPE = "Bearer"

        private const val INVALID_PASSWORD = "invalid-password"
        private const val INVALID_REFRESH_TOKEN = "invalid-refresh-token"

        private const val INVALID_CREDENTIALS = "Invalid credentials"
        private const val USER_NOT_ACTIVE = "User is not active"
        private const val INVALID_REFRESH_TOKEN_MESSAGE = "Invalid or expired refresh token"
    }
}
