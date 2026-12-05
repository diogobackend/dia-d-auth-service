import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.LoginRequest
import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.LogoutRequest
import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.RefreshTokenRequest
import com.diadsimulation.auth.app.adapter.input.rest.dtos.responses.LoginResponse
import com.diadsimulation.auth.app.adapter.input.rest.exception.ApiErrorResponse
import com.diadsimulation.auth.core.common.Messages.INTERNAL_SERVER_ERROR_MESSAGE
import com.diadsimulation.auth.core.common.Messages.INVALID_CREDENTIALS
import com.diadsimulation.auth.core.common.Messages.INVALID_REFRESH_TOKEN
import com.diadsimulation.auth.core.common.Messages.INVALID_REQUEST_DATA
import com.diadsimulation.auth.core.common.Messages.USER_NOT_ACTIVE
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.RequestBody

@Tag(
    name = "Users",
    description = "Operações relacionadas ao gerenciamento de usuários",
)
interface AuthApi {
    @Operation(
        summary = "Autenticar usuário",
        description = "Valida e-mail ou login e senha e retorna o access token e o refresh token.",
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Autenticação realizada com sucesso",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = LoginResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "400",
                description = INVALID_REQUEST_DATA,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "401",
                description = INVALID_CREDENTIALS,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "403",
                description = USER_NOT_ACTIVE,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "500",
                description = INTERNAL_SERVER_ERROR_MESSAGE,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
        ],
    )
    fun login(
        @Valid @RequestBody request: LoginRequest,
    ): ResponseEntity<LoginResponse>

    @Operation(
        summary = "Renovar tokens de autenticação",
        description = "Valida o refresh token, revoga o token anterior e retorna novos tokens de autenticação.",
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Tokens renovados com sucesso",
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = LoginResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "400",
                description = INVALID_REQUEST_DATA,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "401",
                description = INVALID_REFRESH_TOKEN,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "403",
                description = USER_NOT_ACTIVE,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
            ApiResponse(
                responseCode = "500",
                description = INTERNAL_SERVER_ERROR_MESSAGE,
                content = [
                    Content(
                        mediaType = "application/json",
                        schema = Schema(implementation = ApiErrorResponse::class),
                    ),
                ],
            ),
        ],
    )
    fun refresh(
        @Valid @RequestBody request: RefreshTokenRequest,
    ): ResponseEntity<LoginResponse>

    @Operation(summary = "Logout user")
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "204", description = "Logout successful"),
            ApiResponse(responseCode = "400", description = "Invalid request data"),
            ApiResponse(responseCode = "500", description = "Internal server error"),
        ],
    )
    fun logout(
        @Valid @RequestBody request: LogoutRequest,
    ): ResponseEntity<Void>
}
