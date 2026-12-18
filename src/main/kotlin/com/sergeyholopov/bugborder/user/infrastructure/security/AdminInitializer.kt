package com.sergeyholopov.bugborder.user.infrastructure.security

import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserUseCase
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component
import java.security.SecureRandom
import java.util.Base64

@Component
class AdminInitializer(
    private val properties: AdminBootstrapProperties,
    private val userRepository: UserRepository,
    private val createUserUseCase: CreateUserUseCase,
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        if (!properties.enabled || userRepository.existsByType(UserType.ADMIN)) {
            return
        }

        val password = generatePassword()
        createUserUseCase.execute(
            CreateUserCommand(
                email = properties.email,
                name = properties.name,
                password = password,
                type = UserType.ADMIN,
            ),
        )

        logger.warn(
            "Bootstrap administrator created. Email: {} Temporary password: {} Save it now; it will not be shown again.",
            properties.email,
            password,
        )
    }

    private fun generatePassword(): String {
        val bytes = ByteArray(properties.passwordBytes)
        secureRandom.nextBytes(bytes)
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private companion object {
        val logger = LoggerFactory.getLogger(AdminInitializer::class.java)
        val secureRandom = SecureRandom()
    }
}
