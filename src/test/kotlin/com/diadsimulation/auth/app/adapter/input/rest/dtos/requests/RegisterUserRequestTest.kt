package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildRegisterUserRequest
import com.diadsimulation.auth.core.common.Messages.ADDRESS_MAX_LENGTH
import com.diadsimulation.auth.core.common.Messages.BIRTH_DATE_FUTURE
import com.diadsimulation.auth.core.common.Messages.CPF_MAX_LENGTH
import com.diadsimulation.auth.core.common.Messages.EMAIL_INVALID
import com.diadsimulation.auth.core.common.Messages.EMAIL_MAX_LENGTH
import com.diadsimulation.auth.core.common.Messages.EMAIL_REQUIRED
import com.diadsimulation.auth.core.common.Messages.LOGIN_LENGTH
import com.diadsimulation.auth.core.common.Messages.LOGIN_LOWERCASE_REQUIRED
import com.diadsimulation.auth.core.common.Messages.LOGIN_MUST_START_WITH_LETTER
import com.diadsimulation.auth.core.common.Messages.LOGIN_REQUIRED
import com.diadsimulation.auth.core.common.Messages.LOGIN_WHITESPACE_NOT_ALLOWED
import com.diadsimulation.auth.core.common.Messages.NAME_MAX_LENGTH
import com.diadsimulation.auth.core.common.Messages.NAME_REQUIRED
import com.diadsimulation.auth.core.common.Messages.PASSWORD_LENGTH
import com.diadsimulation.auth.core.common.Messages.PASSWORD_REQUIRED
import com.diadsimulation.auth.core.common.Messages.PHONE_MAX_LENGTH
import com.diadsimulation.auth.core.common.Messages.RG_MAX_LENGTH
import jakarta.validation.Validation
import jakarta.validation.Validator
import jakarta.validation.ValidatorFactory
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.time.LocalDate

class RegisterUserRequestTest {
    @Test
    fun `should create request with default optional fields`() {
        val request =
            RegisterUserRequest(
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                password = PASSWORD,
            )

        assertEquals(NAME, request.name)
        assertEquals(EMAIL, request.email)
        assertEquals(LOGIN, request.login)
        assertEquals(PASSWORD, request.password)

        assertNull(request.phone)
        assertNull(request.address)
        assertNull(request.cpf)
        assertNull(request.rg)
        assertNull(request.birthDate)

        assertValidRequest(request)
    }

    @Test
    fun `should create request with all fields`() {
        val request = buildCompleteRequest()

        assertEquals(NAME, request.name)
        assertEquals(EMAIL, request.email)
        assertEquals(LOGIN, request.login)
        assertEquals(PASSWORD, request.password)
        assertEquals(PHONE, request.phone)
        assertEquals(ADDRESS, request.address)
        assertEquals(CPF, request.cpf)
        assertEquals(RG, request.rg)
        assertEquals(BIRTH_DATE, request.birthDate)

        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_REQUESTS_SOURCE)
    fun `should accept valid request`(
        request: RegisterUserRequest,
    ) {
        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(INVALID_REQUESTS_SOURCE)
    fun `should reject invalid request`(
        request: RegisterUserRequest,
        field: String,
        message: String,
    ) {
        assertViolation(
            request = request,
            field = field,
            message = message,
        )
    }

    private fun assertValidRequest(request: RegisterUserRequest) {
        assertTrue(validator.validate(request).isEmpty())
    }

    private fun assertViolation(
        request: RegisterUserRequest,
        field: String,
        message: String,
    ) {
        val violations = validator.validate(request)

        assertTrue(
            violations.any {
                it.propertyPath.toString() == field &&
                        it.message == message
            },
        )
    }

    companion object {
        private const val NAME = "Diogo Ferreira"
        private const val EMAIL = "candidate@diadsimulation.com"
        private const val LOGIN = "dio123"
        private const val PASSWORD = "Diad@123456"
        private const val PHONE = "98999999999"
        private const val ADDRESS = "Test address"
        private const val CPF = "12345678900"
        private const val RG = "123456789"

        private const val EMPTY = ""
        private const val BLANK = "   "
        private const val CHARACTER = "a"

        private const val INVALID_EMAIL = "invalid-email"
        private const val INVALID_LOGIN_START = "1candidate"
        private const val UPPERCASE_LOGIN = "candidateABC"
        private const val LOGIN_WITH_WHITESPACE = "candidate abc"

        private const val MIN_NAME_LENGTH = 1
        private const val MAX_NAME_LENGTH = 150

        private const val MAX_EMAIL_LENGTH = 255

        private const val MIN_LOGIN_LENGTH = 3
        private const val MAX_LOGIN_LENGTH = 35

        private const val MIN_PASSWORD_LENGTH = 8
        private const val MAX_PASSWORD_LENGTH = 100

        private const val MAX_PHONE_LENGTH = 30
        private const val MAX_ADDRESS_LENGTH = 500
        private const val MAX_CPF_LENGTH = 14
        private const val MAX_RG_LENGTH = 20

        private const val NAME_FIELD = "name"
        private const val EMAIL_FIELD = "email"
        private const val LOGIN_FIELD = "login"
        private const val PASSWORD_FIELD = "password"
        private const val PHONE_FIELD = "phone"
        private const val ADDRESS_FIELD = "address"
        private const val CPF_FIELD = "cpf"
        private const val RG_FIELD = "rg"
        private const val BIRTH_DATE_FIELD = "birthDate"

        private const val VALID_REQUESTS_SOURCE = "validRequests"
        private const val INVALID_REQUESTS_SOURCE = "invalidRequests"

        private val BIRTH_DATE = LocalDate.of(2000, 1, 1)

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
            buildRegisterUserRequest(
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                password = PASSWORD,
                phone = PHONE,
                address = ADDRESS,
                cpf = CPF,
                rg = RG,
                birthDate = BIRTH_DATE,
            )

        @JvmStatic
        fun validRequests() =
            listOf(
                buildRegisterUserRequest(),
                buildCompleteRequest(),
                buildRegisterUserRequest(
                    name = CHARACTER.repeat(MIN_NAME_LENGTH),
                ),
                buildRegisterUserRequest(
                    name = CHARACTER.repeat(MAX_NAME_LENGTH),
                ),
                buildRegisterUserRequest(
                    login = CHARACTER.repeat(MIN_LOGIN_LENGTH),
                ),
                buildRegisterUserRequest(
                    login = CHARACTER.repeat(MAX_LOGIN_LENGTH),
                ),
                buildRegisterUserRequest(
                    password = CHARACTER.repeat(MIN_PASSWORD_LENGTH),
                ),
                buildRegisterUserRequest(
                    password = CHARACTER.repeat(MAX_PASSWORD_LENGTH),
                ),
                buildRegisterUserRequest(
                    phone = CHARACTER.repeat(MAX_PHONE_LENGTH),
                ),
                buildRegisterUserRequest(
                    address = CHARACTER.repeat(MAX_ADDRESS_LENGTH),
                ),
                buildRegisterUserRequest(
                    cpf = CHARACTER.repeat(MAX_CPF_LENGTH),
                ),
                buildRegisterUserRequest(
                    rg = CHARACTER.repeat(MAX_RG_LENGTH),
                ),
                buildRegisterUserRequest(
                    birthDate = LocalDate.now(),
                ),
            )

        @JvmStatic
        fun invalidRequests() =
            listOf(
                Arguments.of(
                    buildRegisterUserRequest(name = EMPTY),
                    NAME_FIELD,
                    NAME_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(name = BLANK),
                    NAME_FIELD,
                    NAME_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        name = CHARACTER.repeat(MAX_NAME_LENGTH + 1),
                    ),
                    NAME_FIELD,
                    NAME_MAX_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(email = EMPTY),
                    EMAIL_FIELD,
                    EMAIL_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(email = BLANK),
                    EMAIL_FIELD,
                    EMAIL_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(email = INVALID_EMAIL),
                    EMAIL_FIELD,
                    EMAIL_INVALID,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        email = CHARACTER.repeat(MAX_EMAIL_LENGTH + 1),
                    ),
                    EMAIL_FIELD,
                    EMAIL_MAX_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(login = EMPTY),
                    LOGIN_FIELD,
                    LOGIN_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(login = BLANK),
                    LOGIN_FIELD,
                    LOGIN_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        login = CHARACTER.repeat(MIN_LOGIN_LENGTH - 1),
                    ),
                    LOGIN_FIELD,
                    LOGIN_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        login = CHARACTER.repeat(MAX_LOGIN_LENGTH + 1),
                    ),
                    LOGIN_FIELD,
                    LOGIN_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(login = INVALID_LOGIN_START),
                    LOGIN_FIELD,
                    LOGIN_MUST_START_WITH_LETTER,
                ),
                Arguments.of(
                    buildRegisterUserRequest(login = UPPERCASE_LOGIN),
                    LOGIN_FIELD,
                    LOGIN_LOWERCASE_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(login = LOGIN_WITH_WHITESPACE),
                    LOGIN_FIELD,
                    LOGIN_WHITESPACE_NOT_ALLOWED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(password = EMPTY),
                    PASSWORD_FIELD,
                    PASSWORD_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(password = BLANK),
                    PASSWORD_FIELD,
                    PASSWORD_REQUIRED,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        password = CHARACTER.repeat(MIN_PASSWORD_LENGTH - 1),
                    ),
                    PASSWORD_FIELD,
                    PASSWORD_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        password = CHARACTER.repeat(MAX_PASSWORD_LENGTH + 1),
                    ),
                    PASSWORD_FIELD,
                    PASSWORD_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        phone = CHARACTER.repeat(MAX_PHONE_LENGTH + 1),
                    ),
                    PHONE_FIELD,
                    PHONE_MAX_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        address = CHARACTER.repeat(MAX_ADDRESS_LENGTH + 1),
                    ),
                    ADDRESS_FIELD,
                    ADDRESS_MAX_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        cpf = CHARACTER.repeat(MAX_CPF_LENGTH + 1),
                    ),
                    CPF_FIELD,
                    CPF_MAX_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        rg = CHARACTER.repeat(MAX_RG_LENGTH + 1),
                    ),
                    RG_FIELD,
                    RG_MAX_LENGTH,
                ),
                Arguments.of(
                    buildRegisterUserRequest(
                        birthDate = LocalDate.now().plusDays(1),
                    ),
                    BIRTH_DATE_FIELD,
                    BIRTH_DATE_FUTURE,
                ),
            )
    }
}