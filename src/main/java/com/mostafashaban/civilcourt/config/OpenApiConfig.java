package com.mostafashaban.civilcourt.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Builds the OpenAPI description that springdoc serves at /v3/api-docs and Swagger UI renders.
 *
 * <p>The title, description and version come from application.yml and the server URL is left
 * relative ("/"), so the docs work on any host. The bearer scheme is what puts the "Authorize"
 * button on the page: a token from POST /api/auth/login pasted there is sent as
 * {@code Authorization: Bearer <token>} on every call made from the docs. Requiring it globally
 * also documents the truth, that every endpoint except login needs a token.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER_SCHEME = "bearerAuth";

    @Bean
    public OpenAPI civilCourtOpenAPI(@Value("${app.openapi.title}") String title,
                                     @Value("${app.openapi.description}") String description,
                                     @Value("${app.openapi.version}") String version) {
        return new OpenAPI()
                .info(new Info().title(title).description(description).version(version))
                .servers(List.of(new Server().url("/").description("This host")))
                .components(new Components().addSecuritySchemes(BEARER_SCHEME,
                        new SecurityScheme()
                                .name(BEARER_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("A token from POST /api/auth/login, pasted without the 'Bearer ' prefix.")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER_SCHEME));
    }
}
