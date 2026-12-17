package com.sergeyholopov.bugborder.user.application.usecase.registration

import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import com.sergeyholopov.bugborder.share.exceptions.PasswordEncodingException
import com.sergeyholopov.bugborder.share.exceptions.UserAlreadyExistsException
import com.sergeyholopov.bugborder.share.exceptions.ValidationException
import com.sergeyholopov.bugborder.user.infrastructure.security.JwtUtil
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class RegistrationUseCase(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val userDetailsService: UserDetailsService,
    private val jwtUtil: JwtUtil,
) {

    @Transactional
    fun execute(command: RegistrationCommand): RegistrationResult {
        val email = command.email.trim().lowercase()
        val name = command.name.trim()

        validate(email, name, command.password)
        if (userRepository.existsByEmail(email)) {
            throw UserAlreadyExistsException(email)
        }

        val user = userRepository.create(
            User(
                id = UUID.randomUUID(),
                email = email,
                name = name,
                passwordHash = passwordEncoder.encode(command.password)
                    ?: throw PasswordEncodingException(),
                type = UserType.TESTER,
                createdAt = Instant.now(),
            ),
        )
        val tokens = jwtUtil.issueTokenPair(userDetailsService.loadUserByUsername(user.email))

        return RegistrationResult(
            userId = user.id,
            email = user.email,
            name = user.name,
            type = user.type,
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            accessTokenExpiresAt = tokens.accessTokenExpiresAt,
            refreshTokenExpiresAt = tokens.refreshTokenExpiresAt,
            tokenType = tokens.tokenType,
        )
    }

    private fun validate(email: String, name: String, password: String) {
        if (email.isBlank()) throw ValidationException("Email must not be blank")
        if (name.isBlank()) throw ValidationException("Name must not be blank")
        if (password.isBlank()) throw ValidationException("Password must not be blank")
    }
}
