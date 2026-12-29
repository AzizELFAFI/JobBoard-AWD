package com.awd.gateway;


import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;

@Configuration
@EnableWebFluxSecurity
class SecurityConfig {
    @Bean
    SecurityWebFilterChain security(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(rules -> rules
                        .pathMatchers("/", "/index.html", "/app.js", "/style.css", "/favicon.ico",
                                "/swagger-ui.html", "/swagger-ui/**", "/webjars/**", "/docs/**",
                                "/v3/api-docs/**", "/actuator/health").permitAll()
                        .pathMatchers(HttpMethod.GET, "/api/jobs", "/api/jobs/**",
                                "/api/categories", "/api/categories/**").permitAll()
                        .pathMatchers(HttpMethod.GET, "/mic1/**", "/candidat/**", "/mic3/**",
                                "/api/meetings/**", "/api/notifications/**").hasAnyRole("user", "admin")
                        .pathMatchers("/api/**", "/mic1/**", "/candidat/**", "/mic3/**").hasRole("admin")
                        .anyExchange().denyAll())
                .oauth2ResourceServer(oauth -> oauth.jwt(jwt ->
                        jwt.jwtAuthenticationConverter(new ReactiveJwtAuthenticationConverterAdapter(roles()))))
                .build();
    }

    @Bean
    ReactiveJwtDecoder decoder(@Value("${jobboard-security.issuer}") String issuer,
                               @Value("${jobboard-security.jwks}") String jwks) {
        var decoder = NimbusReactiveJwtDecoder.withJwkSetUri(jwks).build();
        decoder.setJwtValidator(validators(issuer));
        return decoder;
    }

    private JwtAuthenticationConverter roles() {
        var converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realm = jwt.getClaimAsMap("realm_access");
            if (realm == null || !(realm.get("roles") instanceof Collection<?> roles)) return List.of();
            return roles.stream().filter(role -> "user".equals(role) || "admin".equals(role))
                    .<GrantedAuthority>map(role -> new SimpleGrantedAuthority("ROLE_" + role)).toList();
        });
        return converter;
    }

    private DelegatingOAuth2TokenValidator<Jwt> validators(String issuer) {
        return new DelegatingOAuth2TokenValidator<>(
                JwtValidators.createDefaultWithIssuer(issuer),
                new JwtClaimValidator<List<String>>("aud", audience ->
                        audience != null && audience.contains("jobboard-api")));
    }
}
