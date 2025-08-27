package com.eshop.itemservice.config;

import com.eshop.shared.security.JwtAuthFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthFilter jwtAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Public endpoints - read access to items
                .requestMatchers(HttpMethod.GET, "/api/v1/items/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/items/search").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/items/batch").permitAll()
                
                // Health check and API docs
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/swagger-ui/**", "/v3/api-docs/**").permitAll()
                
                // Protected endpoints - require authentication
                .requestMatchers(HttpMethod.POST, "/api/v1/items").authenticated()
                .requestMatchers(HttpMethod.PUT, "/api/v1/items/**").authenticated()
                .requestMatchers(HttpMethod.PATCH, "/api/v1/items/**").authenticated()
                .requestMatchers(HttpMethod.DELETE, "/api/v1/items/**").authenticated()
                .requestMatchers("/api/v1/items/low-stock").authenticated()
                .requestMatchers("/api/v1/items/*/reserve").authenticated()
                
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}