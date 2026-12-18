package com.sergeyholopov.bugborder.infrastructure

import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.bug.infrastructure.persistence.repository.BugRepositoryImpl
import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import com.sergeyholopov.bugborder.user.infrastructure.persistence.repository.UserRepositoryImpl
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@DataJpaTest
@ActiveProfiles("test")
@Import(BugRepositoryImpl::class, UserRepositoryImpl::class)
class PersistenceIntegrationTest {

    @Autowired
    private lateinit var bugRepository: BugRepository

    @Autowired
    private lateinit var userRepository: UserRepository

    @Test
    fun `bug adapter persists tags enums transitions and pagination`() {
        val first = bugRepository.create(
            name = "Broken API",
            description = "Returns an invalid response",
            tags = listOf("api", "critical"),
            strength = Strength.HIGH,
            type = Type.REST,
        )
        bugRepository.create("Data race", "Concurrent update", listOf("db"), Strength.MEDIUM, Type.DATA)

        val stored = bugRepository.get(first.id)
        val page = bugRepository.list(page = 0, size = 1)
        val claimed = bugRepository.claim(first.id)
        val completed = bugRepository.complete(first.id)

        assertEquals(listOf("api", "critical"), stored.tags)
        assertEquals(Strength.HIGH, stored.strength)
        assertEquals(Type.REST, stored.type)
        assertEquals(2, page.totalElements)
        assertEquals(1, page.content.size)
        assertEquals(Status.IN_PROGRESS, claimed.status)
        assertEquals(Status.COMPLETED, completed.status)
    }

    @Test
    fun `user adapter persists roles and supports lookup predicates`() {
        val user = User(
            id = UUID.randomUUID(),
            email = "admin@example.com",
            name = "Admin",
            passwordHash = "hash",
            type = UserType.ADMIN,
            createdAt = Instant.now(),
        )

        userRepository.create(user)

        assertEquals(user, userRepository.findByEmail(user.email))
        assertTrue(userRepository.existsByEmail(user.email))
        assertTrue(userRepository.existsByType(UserType.ADMIN))
    }
}
