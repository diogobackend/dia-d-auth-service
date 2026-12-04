package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildListUsersRequest
import com.diadsimulation.auth.core.common.Messages.INVALID_FILTER_FIELD
import com.diadsimulation.auth.core.common.Messages.INVALID_SORT_FIELD
import com.diadsimulation.auth.core.common.Messages.PAGE_CANNOT_BE_NEGATIVE
import com.diadsimulation.auth.core.common.Messages.PAGE_SIZE_MAX_INVALID
import com.diadsimulation.auth.core.common.Messages.PAGE_SIZE_MIN_INVALID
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
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.data.domain.Sort.Direction.ASC
import org.springframework.data.domain.Sort.Direction.DESC
import java.time.LocalDate

class ListUsersRequestTest {
    @Test
    fun `should create request with default values`() {
        val request = ListUsersRequest()

        assertEquals(DEFAULT_PAGE, request.page)
        assertEquals(DEFAULT_SIZE, request.size)
        assertEquals(NAME_FIELD, request.sortBy)
        assertEquals(ASC, request.direction)

        assertNull(request.filterBy)
        assertNull(request.filterValue)
        assertNull(request.name)
        assertNull(request.email)
        assertNull(request.login)
        assertNull(request.phone)
        assertNull(request.cpf)
        assertNull(request.rg)
        assertNull(request.address)
        assertNull(request.role)
        assertNull(request.status)
        assertNull(request.dateField)
        assertNull(request.dateFrom)
        assertNull(request.dateTo)
        assertNull(request.dateExact)
        assertNull(request.birthDate)
        assertNull(request.createdAt)
        assertNull(request.updatedAt)

        assertTrue(validator.validate(request).isEmpty())
    }

    @Test
    fun `should create request with all fields`() {
        val request =
            buildListUsersRequest(
                page = PAGE,
                size = SIZE,
                sortBy = EMAIL_FIELD,
                direction = DESC,
                filterBy = NAME_FIELD,
                filterValue = NAME,
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                phone = PHONE,
                cpf = CPF,
                rg = RG,
                address = ADDRESS,
                role = CANDIDATE_ROLE,
                status = ACTIVE_STATUS,
                dateField = CREATED_AT_FIELD,
                dateFrom = DATE,
                dateTo = DATE,
                dateExact = DATE,
                birthDate = DATE,
                createdAt = DATE,
                updatedAt = DATE,
            )

        assertEquals(PAGE, request.page)
        assertEquals(SIZE, request.size)
        assertEquals(EMAIL_FIELD, request.sortBy)
        assertEquals(DESC, request.direction)
        assertEquals(NAME_FIELD, request.filterBy)
        assertEquals(NAME, request.filterValue)
        assertEquals(NAME, request.name)
        assertEquals(EMAIL, request.email)
        assertEquals(LOGIN, request.login)
        assertEquals(PHONE, request.phone)
        assertEquals(CPF, request.cpf)
        assertEquals(RG, request.rg)
        assertEquals(ADDRESS, request.address)
        assertEquals(CANDIDATE_ROLE, request.role)
        assertEquals(ACTIVE_STATUS, request.status)
        assertEquals(CREATED_AT_FIELD, request.dateField)
        assertEquals(DATE, request.dateFrom)
        assertEquals(DATE, request.dateTo)
        assertEquals(DATE, request.dateExact)
        assertEquals(DATE, request.birthDate)
        assertEquals(DATE, request.createdAt)
        assertEquals(DATE, request.updatedAt)

        assertTrue(validator.validate(request).isEmpty())
    }

    @Test
    fun `should reject negative page`() {
        assertViolation(
            request = buildListUsersRequest(page = NEGATIVE_PAGE),
            field = PAGE_FIELD,
            message = PAGE_CANNOT_BE_NEGATIVE,
        )
    }

    @Test
    fun `should reject size below minimum`() {
        assertViolation(
            request = buildListUsersRequest(size = INVALID_MIN_SIZE),
            field = SIZE_FIELD,
            message = PAGE_SIZE_MIN_INVALID,
        )
    }

    @Test
    fun `should reject size above maximum`() {
        assertViolation(
            request = buildListUsersRequest(size = INVALID_MAX_SIZE),
            field = SIZE_FIELD,
            message = PAGE_SIZE_MAX_INVALID,
        )
    }

    @ParameterizedTest
    @MethodSource(VALID_PAGE_SIZES_SOURCE)
    fun `should accept valid page size`(size: Int) {
        assertTrue(
            validator.validate(buildListUsersRequest(size = size)).isEmpty(),
        )
    }

    @Test
    fun `should reject invalid sort field`() {
        assertViolation(
            request = buildListUsersRequest(sortBy = INVALID_FIELD),
            field = SORT_BY_FIELD,
            message = INVALID_SORT_FIELD,
        )
    }

    @ParameterizedTest
    @MethodSource(VALID_SORT_FIELDS_SOURCE)
    fun `should accept valid sort fields`(sortBy: String) {
        assertTrue(
            validator.validate(buildListUsersRequest(sortBy = sortBy)).isEmpty(),
        )
    }

    @Test
    fun `should reject invalid filter field`() {
        assertViolation(
            request = buildListUsersRequest(filterBy = INVALID_FIELD),
            field = FILTER_BY_FIELD,
            message = INVALID_FILTER_FIELD,
        )
    }

    @ParameterizedTest
    @MethodSource(VALID_FILTER_FIELDS_SOURCE)
    fun `should accept valid filter fields`(filterBy: String) {
        assertTrue(
            validator.validate(buildListUsersRequest(filterBy = filterBy)).isEmpty(),
        )
    }

    @Test
    fun `should reject invalid role`() {
        assertViolation(
            request = buildListUsersRequest(role = INVALID_ROLE),
            field = ROLE_FIELD,
            message = INVALID_FILTER_FIELD,
        )
    }

    @ParameterizedTest
    @MethodSource(VALID_ROLES_SOURCE)
    fun `should accept valid roles`(role: String) {
        assertTrue(
            validator.validate(buildListUsersRequest(role = role)).isEmpty(),
        )
    }

    @Test
    fun `should reject invalid status`() {
        assertViolation(
            request = buildListUsersRequest(status = INVALID_STATUS),
            field = STATUS_FIELD,
            message = INVALID_FILTER_FIELD,
        )
    }

    @ParameterizedTest
    @MethodSource(VALID_STATUSES_SOURCE)
    fun `should accept valid statuses`(status: String) {
        assertTrue(
            validator.validate(buildListUsersRequest(status = status)).isEmpty(),
        )
    }

    @Test
    fun `should reject invalid date field`() {
        assertViolation(
            request = buildListUsersRequest(dateField = INVALID_DATE_FIELD),
            field = DATE_FIELD,
            message = INVALID_FILTER_FIELD,
        )
    }

    @ParameterizedTest
    @MethodSource(VALID_DATE_FIELDS_SOURCE)
    fun `should accept valid date fields`(dateField: String) {
        assertTrue(
            validator.validate(buildListUsersRequest(dateField = dateField)).isEmpty(),
        )
    }

    private fun assertViolation(
        request: ListUsersRequest,
        field: String,
        message: String,
    ) {
        val violations = validator.validate(request)

        assertEquals(1, violations.size)

        val violation = violations.single()

        assertEquals(field, violation.propertyPath.toString())
        assertEquals(message, violation.message)
    }

    companion object {
        private const val DEFAULT_PAGE = 0
        private const val DEFAULT_SIZE = 10
        private const val PAGE = 2
        private const val SIZE = 20

        private const val NEGATIVE_PAGE = -1
        private const val INVALID_MIN_SIZE = 0
        private const val INVALID_MAX_SIZE = 101
        private const val MIN_SIZE = 1
        private const val MAX_SIZE = 100

        private const val NAME = "Diogo"
        private const val EMAIL = "teste@email.com"
        private const val LOGIN = "diogo123"
        private const val PHONE = "98999999999"
        private const val CPF = "12345678900"
        private const val RG = "123456789"
        private const val ADDRESS = "Test address"

        private const val CANDIDATE_ROLE = "CANDIDATE"
        private const val SCHOOL_ADMIN_ROLE = "SCHOOL_ADMIN"
        private const val PLATFORM_ADMIN_ROLE = "PLATFORM_ADMIN"

        private const val ACTIVE_STATUS = "ACTIVE"
        private const val INACTIVE_STATUS = "INACTIVE"
        private const val BLOCKED_STATUS = "BLOCKED"

        private const val USER_ID_FIELD = "userId"
        private const val NAME_FIELD = "name"
        private const val EMAIL_FIELD = "email"
        private const val LOGIN_FIELD = "login"
        private const val PHONE_FIELD = "phone"
        private const val CPF_FIELD = "cpf"
        private const val RG_FIELD = "rg"
        private const val ADDRESS_FIELD = "address"
        private const val ROLE_FIELD = "role"
        private const val STATUS_FIELD = "status"
        private const val BIRTH_DATE_FIELD = "birthDate"
        private const val CREATED_AT_FIELD = "createdAt"
        private const val UPDATED_AT_FIELD = "updatedAt"
        private const val PAGE_FIELD = "page"
        private const val SIZE_FIELD = "size"
        private const val SORT_BY_FIELD = "sortBy"
        private const val FILTER_BY_FIELD = "filterBy"
        private const val DATE_FIELD = "dateField"

        private const val INVALID_FIELD = "passwordHash"
        private const val INVALID_ROLE = "INVALID_ROLE"
        private const val INVALID_STATUS = "INVALID_STATUS"
        private const val INVALID_DATE_FIELD = "invalidDate"

        private const val VALID_PAGE_SIZES_SOURCE = "validPageSizes"
        private const val VALID_SORT_FIELDS_SOURCE = "validSortFields"
        private const val VALID_FILTER_FIELDS_SOURCE = "validFilterFields"
        private const val VALID_ROLES_SOURCE = "validRoles"
        private const val VALID_STATUSES_SOURCE = "validStatuses"
        private const val VALID_DATE_FIELDS_SOURCE = "validDateFields"

        private val DATE = LocalDate.of(2026, 1, 1)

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
        fun validPageSizes() =
            listOf(
                MIN_SIZE,
                DEFAULT_SIZE,
                MAX_SIZE,
            )

        @JvmStatic
        fun validSortFields() =
            listOf(
                USER_ID_FIELD,
                NAME_FIELD,
                EMAIL_FIELD,
                LOGIN_FIELD,
                ROLE_FIELD,
                STATUS_FIELD,
                PHONE_FIELD,
                CPF_FIELD,
                RG_FIELD,
                ADDRESS_FIELD,
                BIRTH_DATE_FIELD,
                CREATED_AT_FIELD,
                UPDATED_AT_FIELD,
            )

        @JvmStatic
        fun validFilterFields() =
            listOf(
                NAME_FIELD,
                EMAIL_FIELD,
                LOGIN_FIELD,
                ROLE_FIELD,
                STATUS_FIELD,
                PHONE_FIELD,
                CPF_FIELD,
                RG_FIELD,
                ADDRESS_FIELD,
            )

        @JvmStatic
        fun validRoles() =
            listOf(
                PLATFORM_ADMIN_ROLE,
                SCHOOL_ADMIN_ROLE,
                CANDIDATE_ROLE,
            )

        @JvmStatic
        fun validStatuses() =
            listOf(
                ACTIVE_STATUS,
                INACTIVE_STATUS,
                BLOCKED_STATUS,
            )

        @JvmStatic
        fun validDateFields() =
            listOf(
                CREATED_AT_FIELD,
                UPDATED_AT_FIELD,
                BIRTH_DATE_FIELD,
            )
    }
}
