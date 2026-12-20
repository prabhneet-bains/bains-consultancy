package com.bains.res.api.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    @Value("${api.security.key}")
    private String apiKey;

    @Component
    public class ApiKeyAuthFilter extends OncePerRequestFilter {

        private static final String HEADER_NAME = "X-API-KEY";

        @Override
        protected void doFilterInternal(HttpServletRequest request,
                                        HttpServletResponse response,
                                        FilterChain filterChain) throws ServletException, IOException {
            String requestKey = request.getHeader(HEADER_NAME);
            if (apiKey.equals(requestKey)) {
                filterChain.doFilter(request, response);
            } else {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"timestamp\":\"" + java.time.Instant.now()
                        + "\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Invalid API key\",\"path\":\""
                        + request.getRequestURI() + "\"}");
            }
        }

        @Override
        protected boolean shouldNotFilter(HttpServletRequest request) {
            // Allow actuator and swagger endpoints without API key
            String path = request.getRequestURI();
            return path.startsWith("/actuator") || path.startsWith("/v3/api-docs")
                    || path.startsWith("/swagger-ui.html") || path.startsWith("/swagger-ui/");
        }
    }

    public SecurityFilterChain filterChain(HttpSecurity http, ApiKeyAuthFilter apiKeyAuthFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(authz -> authz
                .requestMatchers(new AntPathRequestMatcher("/actuator/**")).permitAll()
                .anyRequest().authenticated()
            )
            .addFilterBefore(apiKeyAuthFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}
