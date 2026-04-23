package com.peoplemanager.peopleapi.config;

import com.peoplemanager.peopleapi.filters.JwtAuthenticationFilter;
import com.peoplemanager.peopleapi.filters.RequestLoggingFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // 👈 AQUI
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final RequestLoggingFilter requestLoggingFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, RequestLoggingFilter requestLoggingFilter) {
        this.jwtFilter = jwtFilter;
        this.requestLoggingFilter = requestLoggingFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // 🔓 Endpoints públicos
                        .requestMatchers(
                                "/login",
                                "/auth/**",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html"
                        ).permitAll()

                        // VERSAO 1 - ESTES CODIGOS COMENTADOS ATRIBURM RESTRIÇÃO POR ROLE
                        // VERSÃO 2 - PERMISSIONS ESTÃO NO BANCO

                        // 📖 GET → USER e ADMIN
                        //.requestMatchers(HttpMethod.GET, "/users/**").hasAnyRole("USER", "ADMIN")
                        //.requestMatchers(HttpMethod.GET, "/roles/**").hasAnyRole("USER", "ADMIN")
                        //.requestMatchers(HttpMethod.GET, "/person/**").hasAnyRole("USER", "ADMIN")
                        //.requestMatchers(HttpMethod.GET, "/correios/**").hasAnyRole("USER", "ADMIN")

                        // ✏️ Escrita → ADMIN
                        //.requestMatchers(HttpMethod.POST, "/users/**").hasRole("ADMIN")
                        //.requestMatchers(HttpMethod.PUT, "/users/**").hasRole("ADMIN")
                        //.requestMatchers(HttpMethod.DELETE, "/users/**").hasRole("ADMIN")

                        //.requestMatchers(HttpMethod.POST, "/person/**").hasRole("ADMIN")
                        //.requestMatchers(HttpMethod.PUT, "/person/**").hasRole("ADMIN")
                        //.requestMatchers(HttpMethod.DELETE, "/person/**").hasRole("ADMIN")

                        //.requestMatchers(HttpMethod.POST, "/roles/**").hasRole("ADMIN")
                        //.requestMatchers(HttpMethod.PUT, "/roles/**").hasRole("ADMIN")
                        //.requestMatchers(HttpMethod.DELETE, "/roles/**").hasRole("ADMIN")

                        // 🔒 Qualquer outro precisa estar autenticado
                        .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(requestLoggingFilter, JwtAuthenticationFilter.class)

                .build();
    }
}