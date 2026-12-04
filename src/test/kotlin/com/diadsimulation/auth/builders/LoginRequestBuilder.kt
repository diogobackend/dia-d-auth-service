package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.LoginRequest

fun buildLoginRequest(
    email: String? = null,
    login: String? = null,
    password: String = "Diad@123456",
) = LoginRequest(
    email = email,
    login = login,
    password = password,
)
