package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildUpdateUserAccessRequest
import com.diadsimulation.auth.core.common.Messages.INVALID_REQUEST_DATA
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserStatus
import jakarta.validation.Validation
import jakarta.validation.Validator
import jakarta.validation.ValidatorFactory
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class UpdateUserAccessRequestTest {
    @Test
    fun `should create request with default values`() {
        val request = UpdateUserAccessRequest()

        assertNull(request.role)
        assertNull(request.status)

        assertInvalidRequest(request)
    }

    @Test
    fun `should create request with all fields`() {
        val request = buildCompleteRequest()

        assertEquals(ROLE, request.role)
        assertEquals(STATUS, request.status)

        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_ROLES_SOURCE)
    fun `should accept request with valid role`(role: UserRole) {
        val request = buildUpdateUserAccessRequest(role = role)

        assertEquals(role, request.role)
        assertNull(request.status)

        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_STATUSES_SOURCE)
    fun `should accept request with valid status`(status: UserStatus) {
        val request = buildUpdateUserAccessRequest(status = status)

        assertNull(request.role)
        assertEquals(status, request.status)

        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_REQUESTS_SOURCE)
    fun `should accept request with role and status`(
        request: UpdateUserAccessRequest,
    ) {
        assertValidRequest(request)
    }

    @Test
    fun `should reject request without role and status`() {
        val request = buildUpdateUserAccessRequest()

        assertInvalidRequest(request)
    }

    private fun assertValidRequest(request: UpdateUserAccessRequest) {
        assertTrue(request.isValid)
        assertTrue(validator.validate(request).isEmpty())
    }

    private fun assertInvalidRequest(request: UpdateUserAccessRequest) {
        assertFalse(request.isValid)

        val violations = validator.validate(request)

        assertEquals(1, violations.size)

        val violation = violations.single()

        assertEquals(VALID_FIELD, violation.propertyPath.toString())
        assertEquals(INVALID_REQUEST_DATA, violation.message)
    }

    companion object {
        private val ROLE = UserRole.CANDIDATE
        private val STATUS = UserStatus.ACTIVE

        private const val VALID_FIELD = "valid"

        private const val VALID_ROLES_SOURCE = "validRoles"
        private const val VALID_STATUSES_SOURCE = "validStatuses"
        private const val VALID_REQUESTS_SOURCE = "validRequests"

        private lateinit var validatorFactory: ValidatorFactory
        private lateinit var validator: Validator

        @JvmStatic
        @BeforeAll
        fun setUp() {
            validatorFactory = Validation.buildDefaultValidatorFactory()
            validator = validatorFactory.validator
        }

        @JvmStatic
        @AfterAll
        fun tearDown() {
            validatorFactory.close()
        }

        private fun buildCompleteRequest() =
            buildUpdateUserAccessRequest(
                role = ROLE,
                status = STATUS,
            )

        @JvmStatic
        fun validRoles() = UserRole.entries.toList()

        @JvmStatic
        fun validStatuses() = UserStatus.entries.toList()

        @JvmStatic
        fun validRequests() =
            UserRole.entries.flatMap { role ->
                UserStatus.entries.map { status ->
                    buildUpdateUserAccessRequest(
                        role = role,
                        status = status,
                    )
                }
            }
    }
}