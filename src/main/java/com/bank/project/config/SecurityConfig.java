package com.bank.project.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // 1. Disable CSRF (Cross-Site Request Forgery)
                // We disable this because REST APIs don't use browser sessions, they use tokens.
                .csrf(AbstractHttpConfigurer::disable)

                // 2. Temporarily permit ALL traffic
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/transactions/**").permitAll() // Open our API
                        .anyRequest().permitAll() // Open everything else (like H2 console if you use it)
                );

        return http.build();
    }
}