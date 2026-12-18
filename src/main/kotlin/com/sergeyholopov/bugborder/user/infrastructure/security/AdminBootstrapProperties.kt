package com.sergeyholopov.bugborder.user.infrastructure.security

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("bootstrap.admin")
data class AdminBootstrapProperties(
    val enabled: Boolean = true,
    val email: String = "admin@bugborder.local",
    val name: String = "Bootstrap Admin",
    val passwordBytes: Int = 24,
) {
    init {
        require(email.isNotBlank()) { "bootstrap.admin.email must not be blank" }
        require(name.isNotBlank()) { "bootstrap.admin.name must not be blank" }
        require(passwordBytes in 16..64) { "bootstrap.admin.password-bytes must be between 16 and 64" }
    }
}
