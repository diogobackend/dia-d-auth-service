package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.ListUsersRequest
import org.springframework.data.domain.Sort.Direction
import org.springframework.data.domain.Sort.Direction.ASC
import java.time.LocalDate

fun buildListUsersRequest(
    page: Int = 0,
    size: Int = 10,
    sortBy: String = "name",
    direction: Direction = ASC,
    filterBy: String? = null,
    filterValue: String? = null,
    name: String? = null,
    email: String? = null,
    login: String? = null,
    phone: String? = null,
    cpf: String? = null,
    rg: String? = null,
    address: String? = null,
    role: String? = null,
    status: String? = null,
    dateField: String? = null,
    dateFrom: LocalDate? = null,
    dateTo: LocalDate? = null,
    dateExact: LocalDate? = null,
    birthDate: LocalDate? = null,
    createdAt: LocalDate? = null,
    updatedAt: LocalDate? = null,
) = ListUsersRequest(
    page = page,
    size = size,
    sortBy = sortBy,
    direction = direction,
    filterBy = filterBy,
    filterValue = filterValue,
    name = name,
    email = email,
    login = login,
    phone = phone,
    cpf = cpf,
    rg = rg,
    address = address,
    role = role,
    status = status,
    dateField = dateField,
    dateFrom = dateFrom,
    dateTo = dateTo,
    dateExact = dateExact,
    birthDate = birthDate,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
