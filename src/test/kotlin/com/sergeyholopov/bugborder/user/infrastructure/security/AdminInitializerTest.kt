package com.sergeyholopov.bugborder.user.infrastructure.security

import com.sergeyholopov.bugborder.support.InMemoryUserRepository
import com.sergeyholopov.bugborder.support.TestPasswordEncoder
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserUseCase
import com.sergeyholopov.bugborder.user.domain.model.UserType
import org.springframework.boot.DefaultApplicationArguments
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AdminInitializerTest {

    @Test
    fun `initializer creates exactly one admin with random encoded password`() {
        val repository = InMemoryUserRepository()
        val initializer = AdminInitializer(
            properties = AdminBootstrapProperties(
                email = "admin@example.com",
                name = "Admin",
                passwordBytes = 24,
            ),
            userRepository = repository,
            createUserUseCase = CreateUserUseCase(repository, TestPasswordEncoder()),
        )

        initializer.run(DefaultApplicationArguments())
        initializer.run(DefaultApplicationArguments())

        val admin = repository.findByEmail("admin@example.com")
        assertEquals(1, repository.users.size)
        assertEquals(UserType.ADMIN, admin.type)
        assertTrue(admin.passwordHash.startsWith("encoded:"))
        assertTrue(admin.passwordHash.removePrefix("encoded:").length >= 22)
    }
}
