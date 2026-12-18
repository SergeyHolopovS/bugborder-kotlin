package com.sergeyholopov.bugborder.user.presentation.controller

import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserResult
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserUseCase
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserResult
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserUseCase
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginCommand
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginResult
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginUseCase
import com.sergeyholopov.bugborder.user.infrastructure.security.JwtCookieService
import com.sergeyholopov.bugborder.user.infrastructure.security.JwtUtil
import com.sergeyholopov.bugborder.user.infrastructure.security.JwtValidationException
import com.sergeyholopov.bugborder.share.config.OpenApiConfig
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.web.csrf.CsrfToken
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api")
@Tag(name = "Users and authentication")
class UserController(
    private val loginUseCase: LoginUseCase,
    private val createUserUseCase: CreateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
    private val jwtUtil: JwtUtil,
    private val jwtCookieService: JwtCookieService,
) {

    @PostMapping("/auth/login")
    fun login(
        @RequestBody command: LoginCommand,
        response: HttpServletResponse,
    ): AuthenticationResponse {
        val result = loginUseCase.execute(command)
        writeCookies(response, result)
        return AuthenticationResponse(result.accessTokenExpiresAt, result.refreshTokenExpiresAt)
    }

    @PostMapping("/auth/refresh")
    fun refresh(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): AuthenticationResponse {
        val refreshToken = jwtCookieService.readRefreshToken(request)
            ?: throw JwtValidationException("Refresh token cookie is missing")
        val tokens = jwtUtil.refreshTokens(refreshToken)
        jwtCookieService.writeTokens(
            response = response,
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            accessTokenExpiresAt = tokens.accessTokenExpiresAt,
            refreshTokenExpiresAt = tokens.refreshTokenExpiresAt,
        )
        return AuthenticationResponse(tokens.accessTokenExpiresAt, tokens.refreshTokenExpiresAt)
    }

    @PostMapping("/auth/logout")
    fun logout(response: HttpServletResponse): ResponseEntity<Void> {
        jwtCookieService.clearTokens(response)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/auth/csrf")
    fun csrf(csrfToken: CsrfToken): CsrfResponse = CsrfResponse(
        headerName = csrfToken.headerName,
        parameterName = csrfToken.parameterName,
        token = csrfToken.token,
    )

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = OpenApiConfig.COOKIE_SECURITY_SCHEME)
    fun createUser(@RequestBody command: CreateUserCommand): ResponseEntity<CreateUserResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(createUserUseCase.execute(command))

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @SecurityRequirement(name = OpenApiConfig.COOKIE_SECURITY_SCHEME)
    fun deleteUser(@PathVariable id: UUID): DeleteUserResult =
        deleteUserUseCase.execute(DeleteUserCommand(id))

    private fun writeCookies(response: HttpServletResponse, result: LoginResult) {
        jwtCookieService.writeTokens(
            response = response,
            accessToken = result.accessToken,
            refreshToken = result.refreshToken,
            accessTokenExpiresAt = result.accessTokenExpiresAt,
            refreshTokenExpiresAt = result.refreshTokenExpiresAt,
        )
    }
}
