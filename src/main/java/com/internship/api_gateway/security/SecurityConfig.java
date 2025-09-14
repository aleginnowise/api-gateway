package com.internship.api_gateway.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {
    private final String[] permitPaths;

    public SecurityConfig(@Value("${security.permit-paths:/auth/login,/auth/register}") String permitPaths) {
        this.permitPaths = permitPaths.split(",");
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http, TokenValidationFilter tokenFilter) {
        http.csrf(ServerHttpSecurity.CsrfSpec::disable);
        http.httpBasic(ServerHttpSecurity.HttpBasicSpec::disable);
        http.formLogin(ServerHttpSecurity.FormLoginSpec::disable);
        http.authorizeExchange(reg -> reg
                .pathMatchers(permitPaths).permitAll()
                .anyExchange().authenticated()
        );
        return http.build();
    }
}