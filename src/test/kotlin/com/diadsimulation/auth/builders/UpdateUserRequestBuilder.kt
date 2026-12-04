package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.UpdateUserRequest
import java.time.LocalDate

fun buildUpdateUserRequest(
    name: String? = null,
    email: String? = null,
    login: String? = null,
    password: String? = null,
    phone: String? = null,
    cpf: String? = null,
    rg: String? = null,
    address: String? = null,
    birthDate: LocalDate? = null,
) = UpdateUserRequest(
    name = name,
    email = email,
    login = login,
    password = password,
    phone = phone,
    cpf = cpf,
    rg = rg,
    address = address,
    birthDate = birthDate,
)
