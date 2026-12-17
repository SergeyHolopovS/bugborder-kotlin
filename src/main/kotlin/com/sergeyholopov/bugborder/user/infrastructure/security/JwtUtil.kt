package com.sergeyholopov.bugborder.user.infrastructure.security

import org.springframework.security.core.userdetails.UserDetails
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.stereotype.Component
import com.sergeyholopov.bugborder.share.exceptions.BasicException
import org.springframework.http.HttpStatus
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.time.Instant
import java.util.Base64
import java.util.UUID
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

@Component
class JwtUtil(
    private val properties: JwtProperties,
    private val objectMapper: ObjectMapper,
    private val userDetailsService: UserDetailsService,
) {

    fun issueTokenPair(userDetails: UserDetails): JwtTokenPair {
        val now = Instant.now()
        val accessExpiresAt = now.plus(properties.accessTokenTtl)
        val refreshExpiresAt = now.plus(properties.refreshTokenTtl)

        return JwtTokenPair(
            accessToken = issueToken(userDetails, TokenType.ACCESS, now, accessExpiresAt),
            refreshToken = issueToken(userDetails, TokenType.REFRESH, now, refreshExpiresAt),
            accessTokenExpiresAt = accessExpiresAt,
            refreshTokenExpiresAt = refreshExpiresAt,
        )
    }

    fun issueAccessToken(userDetails: UserDetails): String {
        val now = Instant.now()
        return issueToken(userDetails, TokenType.ACCESS, now, now.plus(properties.accessTokenTtl))
    }

    fun issueRefreshToken(userDetails: UserDetails): String {
        val now = Instant.now()
        return issueToken(userDetails, TokenType.REFRESH, now, now.plus(properties.refreshTokenTtl))
    }

    fun refreshTokens(refreshToken: String): JwtTokenPair {
        val subject = parseAndValidate(refreshToken, TokenType.REFRESH).subject
        val userDetails = userDetailsService.loadUserByUsername(subject)

        if (!userDetails.isEnabled ||
            !userDetails.isAccountNonLocked ||
            !userDetails.isAccountNonExpired ||
            !userDetails.isCredentialsNonExpired
        ) {
            throw JwtValidationException("User is not allowed to refresh tokens")
        }

        return issueTokenPair(userDetails)
    }

    fun extractSubjectFromAccessToken(accessToken: String): String =
        parseAndValidate(accessToken, TokenType.ACCESS).subject

    private fun issueToken(
        userDetails: UserDetails,
        tokenType: TokenType,
        issuedAt: Instant,
        expiresAt: Instant,
    ): String {
        val header = mapOf(
            "alg" to ALGORITHM,
            "typ" to "JWT",
        )
        val payload = linkedMapOf<String, Any>(
            "sub" to userDetails.username,
            "iss" to properties.issuer,
            "iat" to issuedAt.epochSecond,
            "exp" to expiresAt.epochSecond,
            "jti" to UUID.randomUUID().toString(),
            "token_type" to tokenType.claimValue,
        )
        if (tokenType == TokenType.ACCESS) {
            payload["roles"] = userDetails.authorities.map { it.authority }
        }

        val encodedHeader = encode(objectMapper.writeValueAsBytes(header))
        val encodedPayload = encode(objectMapper.writeValueAsBytes(payload))
        val signingInput = "$encodedHeader.$encodedPayload"
        val signature = encode(sign(signingInput))

        return "$signingInput.$signature"
    }

    private fun parseAndValidate(token: String, expectedType: TokenType): ParsedClaims {
        val parts = token.split('.')
        if (parts.size != JWT_PARTS) {
            throw JwtValidationException("Malformed JWT")
        }

        try {
            val header: Map<String, Any> = objectMapper.readValue(
                DECODER.decode(parts[0]),
                MAP_TYPE,
            )
            if (header["alg"] != ALGORITHM || header["typ"] != "JWT") {
                throw JwtValidationException("Unsupported JWT header")
            }

            val expectedSignature = sign("${parts[0]}.${parts[1]}")
            val actualSignature = DECODER.decode(parts[2])
            if (!MessageDigest.isEqual(expectedSignature, actualSignature)) {
                throw JwtValidationException("Invalid JWT signature")
            }

            val claims: Map<String, Any> = objectMapper.readValue(
                DECODER.decode(parts[1]),
                MAP_TYPE,
            )
            val subject = claims["sub"] as? String
            val issuer = claims["iss"] as? String
            val expiresAt = (claims["exp"] as? Number)?.toLong()
            val tokenType = claims["token_type"] as? String

            if (subject.isNullOrBlank()) {
                throw JwtValidationException("JWT subject is missing")
            }
            if (issuer != properties.issuer) {
                throw JwtValidationException("Invalid JWT issuer")
            }
            if (expiresAt == null || Instant.now().epochSecond >= expiresAt) {
                throw JwtValidationException("JWT has expired")
            }
            if (tokenType != expectedType.claimValue) {
                throw JwtValidationException("Invalid JWT token type")
            }

            return ParsedClaims(subject)
        } catch (exception: JwtValidationException) {
            throw exception
        } catch (exception: Exception) {
            throw JwtValidationException("JWT cannot be parsed", exception)
        }
    }

    private fun sign(signingInput: String): ByteArray {
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(SecretKeySpec(properties.secret.toByteArray(StandardCharsets.UTF_8), HMAC_ALGORITHM))
        return mac.doFinal(signingInput.toByteArray(StandardCharsets.US_ASCII))
    }

    private fun encode(value: ByteArray): String = ENCODER.encodeToString(value)

    private data class ParsedClaims(val subject: String)

    private enum class TokenType(val claimValue: String) {
        ACCESS("access"),
        REFRESH("refresh"),
    }

    private companion object {
        const val ALGORITHM = "HS256"
        const val HMAC_ALGORITHM = "HmacSHA256"
        const val JWT_PARTS = 3

        val ENCODER: Base64.Encoder = Base64.getUrlEncoder().withoutPadding()
        val DECODER: Base64.Decoder = Base64.getUrlDecoder()
        val MAP_TYPE = object : TypeReference<Map<String, Any>>() {}
    }
}

class JwtValidationException(
    detail: String,
    cause: Throwable? = null,
) : BasicException(
    status = HttpStatus.UNAUTHORIZED,
    code = "INVALID_TOKEN",
    message = "Invalid or expired token",
    cause = cause ?: IllegalArgumentException(detail),
)
