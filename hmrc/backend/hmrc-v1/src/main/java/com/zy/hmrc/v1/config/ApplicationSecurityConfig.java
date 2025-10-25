package com.zy.hmrc.v1.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class ApplicationSecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                // Configure Bearer Token (JWT) authentication for protected APIs
                // Deprecated: .oauth2ResourceServer(OAuth2ResourceServerConfigurer::jwt)
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> jwt.jwkSetUri("https://example.com/.well-known/jwks.json")))

                // Authorize requests
                .authorizeHttpRequests(authz -> authz
                        // Permit HMRC callback without authentication
                        .requestMatchers("/api/hmrc/callback").permitAll()
                        // All other requests require a valid Bearer token
                        .anyRequest().authenticated()
                )

                // Disable CSRF (stateless API)
                .csrf(AbstractHttpConfigurer::disable);

        return http.build();
    }
}
