package com.diadsimulation.auth.app.adapter.input.rest.dtos.responses

import com.diadsimulation.auth.builders.buildUpdateUserAccessUserResponse
import com.diadsimulation.auth.core.domain.enums.UserRole.CANDIDATE
import com.diadsimulation.auth.core.domain.enums.UserStatus.ACTIVE
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

class UpdateUserAccessUserResponseTest {
    @Test
    fun `should create response with all fields`() {
        val response =
            buildUpdateUserAccessUserResponse(
                userId = USER_ID,
                name = NAME,
                email = EMAIL,
                role = ROLE,
                status = STATUS,
                birthDate = BIRTH_DATE,
                updatedAt = UPDATED_AT,
            )

        assertEquals(USER_ID, response.userId)
        assertEquals(NAME, response.name)
        assertEquals(EMAIL, response.email)
        assertEquals(ROLE, response.role)
        assertEquals(STATUS, response.status)
        assertEquals(BIRTH_DATE, response.birthDate)
        assertEquals(UPDATED_AT, response.updatedAt)
    }

    @Test
    fun `should create response with null birth date`() {
        val response =
            buildUpdateUserAccessUserResponse(
                userId = USER_ID,
                name = NAME,
                email = EMAIL,
                role = ROLE,
                status = STATUS,
                birthDate = null,
                updatedAt = UPDATED_AT,
            )

        assertEquals(USER_ID, response.userId)
        assertEquals(NAME, response.name)
        assertEquals(EMAIL, response.email)
        assertEquals(ROLE, response.role)
        assertEquals(STATUS, response.status)
        assertEquals(UPDATED_AT, response.updatedAt)

        assertNull(response.birthDate)
    }

    companion object {
        private val USER_ID = UUID.randomUUID()

        private const val NAME = "Diogo Ferreira"
        private const val EMAIL = "candidate@diadsimulation.com"

        private val ROLE = CANDIDATE
        private val STATUS = ACTIVE

        private val BIRTH_DATE = LocalDate.of(2000, 1, 1)
        private val UPDATED_AT = OffsetDateTime.now()
    }
}
