package com.sergeyholopov.bugborder.user.infrastructure.security

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties("security.jwt")
data class JwtProperties(
    val secret: String,
    val issuer: String = "bugborder",
    val accessTokenTtl: Duration = Duration.ofMinutes(15),
    val refreshTokenTtl: Duration = Duration.ofDays(30),
) {
    init {
        require(secret.toByteArray(Charsets.UTF_8).size >= 32) {
            "security.jwt.secret must contain at least 32 bytes"
        }
        require(!accessTokenTtl.isZero && !accessTokenTtl.isNegative) {
            "security.jwt.access-token-ttl must be positive"
        }
        require(!refreshTokenTtl.isZero && !refreshTokenTtl.isNegative) {
            "security.jwt.refresh-token-ttl must be positive"
        }
    }
}
