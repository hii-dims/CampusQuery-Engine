
package com.university.knowledge.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            SecurityContextRepository securityContextRepository)
            throws Exception {

        http
            .csrf(csrf -> {
            })
            .securityContext(context -> context
                    .securityContextRepository(securityContextRepository))
            .sessionManagement(session -> session
                    .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .exceptionHandling(exception -> exception
                    .authenticationEntryPoint((request, response, authException) ->
                            response.sendError(
                                    HttpServletResponse.SC_UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth

                    // Public frontend files
                    .requestMatchers(
                            "/",
                            "/index.html",
                            "/css/**",
                            "/js/**",
                            "/images/**"
                    ).permitAll()

                    // Public authentication and health endpoints
                    .requestMatchers(
                            "/api/auth/register",
                            "/api/auth/login",
                            "/api/auth/csrf",
                            "/api/health"
                    ).permitAll()

                    // Swagger documentation requires authentication.
                    .requestMatchers(
                            "/swagger-ui/**",
                            "/v3/api-docs/**"
                    ).authenticated()

                    // Faculty may delete documents they own.
                    // Ownership is checked inside AdminDocumentService.
                    .requestMatchers(
                            HttpMethod.DELETE,
                            "/api/admin/documents/**"
                    ).hasAnyRole("ADMIN", "FACULTY")

                    // All other admin operations require ADMIN.
                    .requestMatchers("/api/admin/**")
                    .hasRole("ADMIN")

                    // Only faculty and admins may upload documents.
                    .requestMatchers(
                            HttpMethod.POST,
                            "/api/documents/upload"
                    ).hasAnyRole("ADMIN", "FACULTY")

                    // Document endpoints require authentication.
                    .requestMatchers("/api/documents/**")
                    .authenticated()

                    // RAG endpoints require authentication.
                    .requestMatchers("/api/rag/**")
                    .authenticated()

                    // Everything else requires authentication.
                    .anyRequest()
                    .authenticated()
            );

        return http.build();
    }
}
