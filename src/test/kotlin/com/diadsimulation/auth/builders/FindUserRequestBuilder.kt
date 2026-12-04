package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.FindUserRequest
import java.util.UUID

fun buildFindUserRequest(
    userId: UUID? = null,
    email: String? = null,
    login: String? = null,
    cpf: String? = null,
    rg: String? = null,
) = FindUserRequest(
    userId = userId,
    email = email,
    login = login,
    cpf = cpf,
    rg = rg,
)
