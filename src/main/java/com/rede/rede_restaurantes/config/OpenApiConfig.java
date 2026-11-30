
package com.rede.rede_restaurantes.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {

        final String esquemaSeguranca = "bearerAuth";

        return new OpenAPI()
            .addSecurityItem(
                new SecurityRequirement().addList(esquemaSeguranca)
            )
            .components(
                new Components().addSecuritySchemes(
                    esquemaSeguranca,
                    new SecurityScheme()
                        .name(esquemaSeguranca)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                )
            );
    }
}
