package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import jakarta.validation.constraints.NotBlank

data class LogoutRequest(
    @field:NotBlank
    val refreshToken: String,
)
