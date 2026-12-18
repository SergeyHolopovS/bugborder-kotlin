package com.sergeyholopov.bugborder

import com.sergeyholopov.bugborder.bug.infrastructure.persistence.repository.BugJpaRepository
import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import com.sergeyholopov.bugborder.user.infrastructure.persistence.repository.UserJpaRepository
import jakarta.servlet.http.Cookie
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertFalse

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiAcceptanceTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var objectMapper: ObjectMapper

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var userJpaRepository: UserJpaRepository

    @Autowired
    private lateinit var bugJpaRepository: BugJpaRepository

    @Autowired
    private lateinit var passwordEncoder: PasswordEncoder

    @BeforeEach
    fun cleanDatabase() {
        bugJpaRepository.deleteAll()
        userJpaRepository.deleteAll()
    }

    @Test
    fun `tester logs in through cookie creates and reads paged bug report`() {
        createUser("tester@example.com", "password", UserType.TESTER)
        val accessCookie = login("tester@example.com", "password")

        mockMvc.perform(
            post("/api/bugs")
                .cookie(accessCookie)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        mapOf(
                            "name" to "Broken login",
                            "description" to "Submit does nothing",
                            "tags" to listOf("auth"),
                            "strength" to "HIGH",
                            "type" to "REST",
                        ),
                    ),
                ),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.bug.status").value("OPEN"))

        mockMvc.perform(get("/api/bugs?page=0&size=20").cookie(accessCookie))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].name").value("Broken login"))
    }

    @Test
    fun `role policy protects claim and delete operations`() {
        createUser("tester@example.com", "password", UserType.TESTER)
        createUser("resolver@example.com", "password", UserType.RESOLVER)
        createUser("admin@example.com", "password", UserType.ADMIN)

        val testerCookie = login("tester@example.com", "password")
        val resolverCookie = login("resolver@example.com", "password")
        val adminCookie = login("admin@example.com", "password")
        val bugId = createBug(testerCookie)

        mockMvc.perform(post("/api/bugs/$bugId/claim").cookie(testerCookie).with(csrf()))
            .andExpect(status().isForbidden)

        mockMvc.perform(post("/api/bugs/$bugId/claim").cookie(resolverCookie).with(csrf()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.bug.status").value("IN_PROGRESS"))

        mockMvc.perform(post("/api/bugs/$bugId/complete").cookie(resolverCookie).with(csrf()))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.bug.status").value("COMPLETED"))

        mockMvc.perform(delete("/api/bugs/$bugId").cookie(adminCookie).with(csrf()))
            .andExpect(status().isOk)
    }

    @Test
    fun `admin creates users with arbitrary role`() {
        createUser("admin@example.com", "password", UserType.ADMIN)
        val adminCookie = login("admin@example.com", "password")

        mockMvc.perform(
            post("/api/users")
                .cookie(adminCookie)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        mapOf(
                            "email" to "resolver@example.com",
                            "name" to "Resolver",
                            "password" to "password",
                            "type" to "RESOLVER",
                        ),
                    ),
                ),
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.type").value("RESOLVER"))
    }

    @Test
    fun `anonymous access is rejected and public registration does not exist`() {
        mockMvc.perform(get("/api/bugs"))
            .andExpect(status().isUnauthorized)

        mockMvc.perform(
            post("/api/auth/registration")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"),
        ).andExpect(status().isNotFound)
    }

    private fun createUser(email: String, password: String, type: UserType) {
        userRepository.create(
            User(
                id = UUID.randomUUID(),
                email = email,
                name = type.name,
                passwordHash = checkNotNull(passwordEncoder.encode(password)),
                type = type,
                createdAt = Instant.now(),
            ),
        )
    }

    private fun login(email: String, password: String): Cookie {
        val response = mockMvc.perform(
            post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(mapOf("email" to email, "password" to password))),
        )
            .andExpect(status().isOk)
            .andReturn()
            .response

        val cookie = response.getCookie("access_token")
        assertFalse(cookie == null, "Login must set access_token cookie")
        return checkNotNull(cookie)
    }

    private fun createBug(accessCookie: Cookie): String {
        val response = mockMvc.perform(
            post("/api/bugs")
                .cookie(accessCookie)
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    objectMapper.writeValueAsString(
                        mapOf(
                            "name" to "Bug",
                            "description" to "Description",
                            "tags" to emptyList<String>(),
                            "strength" to "LOW",
                            "type" to "SYSTEM",
                        ),
                    ),
                ),
        )
            .andExpect(status().isCreated)
            .andReturn()
            .response

        return objectMapper.readTree(response.contentAsByteArray).path("bug").path("id").stringValue()
    }
}
