package com.sergeyholopov.bugborder.share.config

import com.sergeyholopov.bugborder.user.infrastructure.security.JwtCookieProperties
import io.swagger.v3.oas.models.Components
import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.security.SecurityScheme
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class OpenApiConfig(
    private val jwtCookieProperties: JwtCookieProperties,
) {

    @Bean
    fun bugBorderOpenApi(): OpenAPI = OpenAPI()
        .info(
            Info()
                .title("Bug Border API")
                .description("API for bug reports, users and authentication")
                .version("1.0"),
        )
        .components(
            Components().addSecuritySchemes(
                COOKIE_SECURITY_SCHEME,
                SecurityScheme()
                    .type(SecurityScheme.Type.APIKEY)
                    .`in`(SecurityScheme.In.COOKIE)
                    .name(jwtCookieProperties.accessTokenName),
            ),
        )

    companion object {
        const val COOKIE_SECURITY_SCHEME = "cookieAuth"
    }
}
