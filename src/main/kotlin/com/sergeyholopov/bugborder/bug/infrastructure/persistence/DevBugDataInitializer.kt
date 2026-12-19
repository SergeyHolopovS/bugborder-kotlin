package com.sergeyholopov.bugborder.bug.infrastructure.persistence

import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import com.sergeyholopov.bugborder.bug.infrastructure.persistence.entity.BugJpaEntity
import com.sergeyholopov.bugborder.bug.infrastructure.persistence.repository.BugJpaRepository
import org.slf4j.LoggerFactory
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.context.annotation.Profile
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Component
@Profile("dev")
class DevBugDataInitializer(
    private val bugJpaRepository: BugJpaRepository,
) : ApplicationRunner {

    @Transactional
    override fun run(args: ApplicationArguments) {
        val missingBugs = testBugs.filterNot { bugJpaRepository.existsById(it.id) }
        if (missingBugs.isEmpty()) {
            return
        }

        bugJpaRepository.saveAll(missingBugs)
        logger.info("Created {} test bug reports for the dev profile", missingBugs.size)
    }

    private companion object {
        val logger = LoggerFactory.getLogger(DevBugDataInitializer::class.java)

        val testBugs = listOf(
            BugJpaEntity(
                id = UUID.fromString("10000000-0000-0000-0000-000000000001"),
                name = "Login button does not respond",
                description = "The submit button stays inactive after valid credentials are entered.",
                tags = listOf("auth", "frontend"),
                status = Status.OPEN,
                strength = Strength.HIGH,
                type = Type.REST,
            ),
            BugJpaEntity(
                id = UUID.fromString("10000000-0000-0000-0000-000000000002"),
                name = "Duplicate users after retry",
                description = "Retrying a timed-out create-user request can insert a duplicate record.",
                tags = listOf("users", "database"),
                status = Status.OPEN,
                strength = Strength.HIGH,
                type = Type.DATA,
            ),
            BugJpaEntity(
                id = UUID.fromString("10000000-0000-0000-0000-000000000003"),
                name = "Incorrect pagination metadata",
                description = "The last-page flag is false when the result count exactly matches the page size.",
                tags = listOf("api", "pagination"),
                status = Status.IN_PROGRESS,
                strength = Strength.MEDIUM,
                type = Type.REST,
            ),
            BugJpaEntity(
                id = UUID.fromString("10000000-0000-0000-0000-000000000004"),
                name = "Health check is slow after startup",
                description = "The first health request takes several seconds while the connection pool warms up.",
                tags = listOf("health", "performance"),
                status = Status.IN_PROGRESS,
                strength = Strength.LOW,
                type = Type.SYSTEM,
            ),
            BugJpaEntity(
                id = UUID.fromString("10000000-0000-0000-0000-000000000005"),
                name = "Refresh cookie path is too broad",
                description = "The refresh token cookie is sent to endpoints outside the authentication API.",
                tags = listOf("security", "cookies"),
                status = Status.COMPLETED,
                strength = Strength.MEDIUM,
                type = Type.SYSTEM,
            ),
            BugJpaEntity(
                id = UUID.fromString("10000000-0000-0000-0000-000000000006"),
                name = "Tags lose their original order",
                description = "Bug tags are returned in a different order after the report is reloaded.",
                tags = listOf("tags", "persistence"),
                status = Status.COMPLETED,
                strength = Strength.LOW,
                type = Type.DATA,
            ),
        )
    }
}
