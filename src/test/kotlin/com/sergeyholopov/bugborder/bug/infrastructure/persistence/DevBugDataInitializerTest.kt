package com.sergeyholopov.bugborder.bug.infrastructure.persistence

import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.infrastructure.persistence.repository.BugJpaRepository
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.DefaultApplicationArguments
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.ActiveProfiles
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@SpringBootTest(
    properties = [
        "spring.datasource.url=jdbc:h2:mem:dev-initializer-test;MODE=PostgreSQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "bootstrap.admin.enabled=false",
        "springdoc.api-docs.enabled=false",
        "springdoc.swagger-ui.enabled=false",
    ],
)
@ActiveProfiles("dev")
class DevBugDataInitializerTest {

    @Autowired
    private lateinit var initializer: DevBugDataInitializer

    @Autowired
    private lateinit var bugJpaRepository: BugJpaRepository

    @Test
    fun `dev profile creates varied test bugs without duplicates`() {
        val initiallyCreated = bugJpaRepository.findAll()

        initializer.run(DefaultApplicationArguments())

        assertEquals(6, initiallyCreated.size)
        assertEquals(6, bugJpaRepository.count())
        assertEquals(Status.entries.toSet(), initiallyCreated.map { it.status }.toSet())
        assertTrue(initiallyCreated.all { it.tags.isNotEmpty() })
    }
}
