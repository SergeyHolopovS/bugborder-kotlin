package com.sergeyholopov.bugborder.user.application.usecase.login

import com.sergeyholopov.bugborder.user.infrastructure.security.JwtUtil
import com.sergeyholopov.bugborder.share.exceptions.InvalidCredentialsException
import com.sergeyholopov.bugborder.share.exceptions.ValidationException
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.AuthenticationException
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service

@Service
class LoginUseCase(
    private val authenticationManager: AuthenticationManager,
    private val jwtUtil: JwtUtil,
) {

    fun execute(command: LoginCommand): LoginResult {
        val email = command.email.trim().lowercase()
        if (email.isBlank() || command.password.isBlank()) {
            throw ValidationException("Email and password must not be blank")
        }

        val authentication = try {
            authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, command.password),
            )
        } catch (exception: AuthenticationException) {
            throw InvalidCredentialsException(exception)
        }
        val userDetails = authentication.principal as? UserDetails
            ?: throw InvalidCredentialsException()
        val tokens = jwtUtil.issueTokenPair(userDetails)

        return LoginResult(
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            accessTokenExpiresAt = tokens.accessTokenExpiresAt,
            refreshTokenExpiresAt = tokens.refreshTokenExpiresAt,
            tokenType = tokens.tokenType,
        )
    }
}
