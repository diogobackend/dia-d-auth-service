package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.core.common.Messages.DATE_FIELD_REQUIRED
import com.diadsimulation.auth.core.common.Messages.FILTER_PARAMETERS_REQUIRED
import com.diadsimulation.auth.core.domain.model.PagedResult
import com.diadsimulation.auth.core.domain.model.User
import com.diadsimulation.auth.core.domain.model.UserSearchCriteria
import com.diadsimulation.auth.core.port.input.ListUsersInputPort
import com.diadsimulation.auth.core.port.output.UserRepositoryOutputPort
import com.diadsimulation.observability.annotation.LogExecution

@LogExecution
open class ListUsersUseCaseImplementation(
    private val userRepositoryOutputPort: UserRepositoryOutputPort,
) : ListUsersInputPort {
    override fun execute(criteria: UserSearchCriteria): PagedResult<User> {
        require(
            (criteria.filterBy == null) == (criteria.filterValue == null),
        ) {
            FILTER_PARAMETERS_REQUIRED
        }

        require(
            criteria.dateField != null ||
                (
                    criteria.dateFrom == null &&
                        criteria.dateTo == null &&
                        criteria.dateExact == null
                ),
        ) {
            DATE_FIELD_REQUIRED
        }

        return userRepositoryOutputPort.findAll(criteria)
    }
}
