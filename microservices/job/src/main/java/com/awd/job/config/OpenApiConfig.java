package com.awd.job.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI jobOpenApi(@Value("${jobboard-security.issuer}") String issuer) {
        return new OpenAPI()
                .components(new Components().addSecuritySchemes("keycloak",
                        new SecurityScheme().type(SecurityScheme.Type.OAUTH2)
                                .flows(new OAuthFlows().authorizationCode(new OAuthFlow()
                                        .authorizationUrl(issuer + "/protocol/openid-connect/auth")
                                        .tokenUrl(issuer + "/protocol/openid-connect/token")
                                        .scopes(new Scopes().addString("openid", "Identité OpenID Connect"))))))
                .addSecurityItem(new SecurityRequirement().addList("keycloak", "openid"))
                .info(new Info()
                        .title("Job Microservice API")
                        .version("1.0.0")
                        .description("REST API to manage jobs and their categories " +
                                "(one category has many jobs, each job belongs to exactly one category).")
                        .contact(new Contact().name("Badia Abouhdid")))
                .servers(List.of(new Server().url("/").description("Hôte courant")));
    }
}
