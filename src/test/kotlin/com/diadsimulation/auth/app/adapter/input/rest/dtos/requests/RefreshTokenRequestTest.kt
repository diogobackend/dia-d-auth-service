package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildRefreshTokenRequest
import jakarta.validation.Validation
import jakarta.validation.Validator
import jakarta.validation.ValidatorFactory
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

class RefreshTokenRequestTest {
    @Test
    fun `should create request with valid refresh token`() {
        val request =
            buildRefreshTokenRequest(
                refreshToken = REFRESH_TOKEN,
            )

        assertEquals(REFRESH_TOKEN, request.refreshToken)
        assertTrue(validator.validate(request).isEmpty())
    }

    @ParameterizedTest
    @MethodSource(INVALID_REQUESTS_SOURCE)
    fun `should reject request with invalid refresh token`(request: RefreshTokenRequest) {
        assertInvalidRequest(request)
    }

    private fun assertInvalidRequest(request: RefreshTokenRequest) {
        val violations = validator.validate(request)

        assertEquals(1, violations.size)

        val violation = violations.single()

        assertEquals(REFRESH_TOKEN_FIELD, violation.propertyPath.toString())
        assertEquals(NOT_BLANK_MESSAGE_TEMPLATE, violation.messageTemplate)
    }

    companion object {
        private const val REFRESH_TOKEN = "valid-refresh-token"
        private const val REFRESH_TOKEN_FIELD = "refreshToken"

        private const val EMPTY = ""
        private const val BLANK = "   "
        private const val TAB = "\t"
        private const val NEW_LINE = "\n"

        private const val NOT_BLANK_MESSAGE_TEMPLATE =
            "{jakarta.validation.constraints.NotBlank.message}"

        private const val INVALID_REQUESTS_SOURCE =
            "invalidRequests"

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

        @JvmStatic
        fun invalidRequests() =
            listOf(
                buildRefreshTokenRequest(refreshToken = EMPTY),
                buildRefreshTokenRequest(refreshToken = BLANK),
                buildRefreshTokenRequest(refreshToken = TAB),
                buildRefreshTokenRequest(refreshToken = NEW_LINE),
            )
    }
}
