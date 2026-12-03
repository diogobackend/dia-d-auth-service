package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import jakarta.validation.constraints.NotBlank

data class RefreshTokenRequest(
    @field:NotBlank
    val refreshToken: String,
)
