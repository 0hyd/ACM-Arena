package com.acmarena.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

import static org.springframework.http.HttpMethod.*;

@Configuration(proxyBeanMethods = false)
public class SecurityConfig {
    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, Environment env) throws Exception {
        // 前端读 XSRF-TOKEN，写请求带 X-XSRF-TOKEN。登录会话 Cookie 仍为 HttpOnly。
        var csrfHandler = new CsrfTokenRequestAttributeHandler();
        csrfHandler.setCsrfRequestAttributeName(null);

        http.csrf(csrf -> csrf
                .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(csrfHandler))
            .requestCache(cache -> cache.disable())
            .logout(logout -> logout.disable())
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> {
                auth.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
                if (env.matchesProfiles("dev & !prod")) {
                    auth.requestMatchers(GET, "/doc.html", "/webjars/**", "/v3/api-docs",
                            "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll();
                }
                auth.requestMatchers(OPTIONS, "/api/auth/login").permitAll()
                    .requestMatchers(POST, "/api/auth/login").permitAll()
                    .requestMatchers(POST, "/api/auth/logout").authenticated()
                    .requestMatchers(GET, "/api/problems", "/api/problems/{id:[0-9]+}",
                            "/api/rankings").authenticated()
                    .requestMatchers(POST, "/api/submissions").hasRole("STUDENT")
                    .requestMatchers(GET, "/api/submissions", "/api/submissions/{id:[0-9]+}")
                        .hasRole("STUDENT")
                    .requestMatchers(POST, "/api/admin/problems").hasRole("ADMIN")
                    .anyRequest().denyAll();
            });
        return http.build();
    }
}
