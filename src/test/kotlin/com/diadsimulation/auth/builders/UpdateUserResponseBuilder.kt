package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.responses.UpdateUserResponse
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

fun buildUpdateUserResponse(
    userId: UUID = UUID.randomUUID(),
    name: String = "Diogo Ferreira",
    email: String = "candidate@diadsimulation.com",
    login: String = "dio123",
    phone: String? = null,
    cpf: String? = null,
    rg: String? = null,
    address: String? = null,
    birthDate: LocalDate? = null,
    updatedAt: OffsetDateTime = OffsetDateTime.now(),
) = UpdateUserResponse(
    userId = userId,
    name = name,
    email = email,
    login = login,
    phone = phone,
    cpf = cpf,
    rg = rg,
    address = address,
    birthDate = birthDate,
    updatedAt = updatedAt,
)
