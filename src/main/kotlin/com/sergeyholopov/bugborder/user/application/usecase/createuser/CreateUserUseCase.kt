package com.sergeyholopov.bugborder.user.application.usecase.createuser

import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import com.sergeyholopov.bugborder.share.exceptions.PasswordEncodingException
import com.sergeyholopov.bugborder.share.exceptions.UserAlreadyExistsException
import com.sergeyholopov.bugborder.share.exceptions.ValidationException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class CreateUserUseCase(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
) {

    @Transactional
    fun execute(command: CreateUserCommand): CreateUserResult {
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
                type = command.type,
                createdAt = Instant.now(),
            ),
        )

        return CreateUserResult(
            id = user.id,
            email = user.email,
            name = user.name,
            type = user.type,
            createdAt = user.createdAt,
        )
    }

    private fun validate(email: String, name: String, password: String) {
        if (email.isBlank()) throw ValidationException("Email must not be blank")
        if (name.isBlank()) throw ValidationException("Name must not be blank")
        if (password.isBlank()) throw ValidationException("Password must not be blank")
    }
}
