package com.connect.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Dedicated security chain for actuator endpoints.
 *
 * <p>Runs before the main application chain and keeps probes reachable for the
 * load balancer while denying every other actuator endpoint. In production the
 * actuator is additionally bound to a separate loopback-only management port
 * and only {@code health} is exposed (see application-prod.yml).
 */
@Configuration
public class ActuatorSecurityConfig {

    private final RestAccessDeniedHandler accessDeniedHandler;

    public ActuatorSecurityConfig(RestAccessDeniedHandler accessDeniedHandler) {
        this.accessDeniedHandler = accessDeniedHandler;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain actuatorSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/actuator/**")
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/health").permitAll()
                        .anyRequest().denyAll())
                .exceptionHandling(ex -> ex.accessDeniedHandler(accessDeniedHandler));

        return http.build();
    }
}
