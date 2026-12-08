package com.diadsimulation.auth.app.adapter.input.rest.controllers

import AuthApi
import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.LoginRequest
import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.LogoutRequest
import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.RefreshTokenRequest
import com.diadsimulation.auth.app.adapter.input.rest.dtos.responses.LoginResponse
import com.diadsimulation.auth.core.port.input.AuthenticateUserInputPort
import com.diadsimulation.auth.core.port.input.LogoutInputPort
import com.diadsimulation.auth.core.port.input.RefreshTokenInputPort
import com.diadsimulation.observability.annotation.LogExecution
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RestController

@RestController
class AuthController(
    private val authenticateUserInputPort: AuthenticateUserInputPort,
    private val refreshTokenInputPort: RefreshTokenInputPort,
    private val logoutInputPort: LogoutInputPort,
) : AuthApi {
    @LogExecution
    @PostMapping("/login")
    override fun login(request: LoginRequest): ResponseEntity<LoginResponse> {
        val tokens =
            authenticateUserInputPort.execute(
                email = request.email,
                password = request.password,
                login = request.login,
            )

        return ResponseEntity.ok(
            LoginResponse(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
            ),
        )
    }

    @LogExecution
    @PostMapping("/refresh")
    override fun refresh(request: RefreshTokenRequest): ResponseEntity<LoginResponse> {
        val tokens = refreshTokenInputPort.execute(request.refreshToken)

        return ResponseEntity.ok(
            LoginResponse(
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
            ),
        )
    }

    @LogExecution
    @PostMapping("/logout")
    override fun logout(request: LogoutRequest): ResponseEntity<Void> {
        logoutInputPort.execute(request.refreshToken)

        return ResponseEntity.noContent().build()
    }
}
