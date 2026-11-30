package com.connect.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Boots the real servlet containers under the prod profile and verifies the
 * actuator is reachable only on its separate loopback management port.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, properties = {
        "DB_URL=jdbc:h2:mem:prod-actuator-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "DB_USERNAME=sa",
        "DB_PASSWORD=test-db-password",
        "DB_MIGRATION_USERNAME=sa",
        "DB_MIGRATION_PASSWORD=test-migration-password",
        "JWT_SECRET=test-jwt-secret-with-at-least-32-characters",
        "GOOGLE_CLIENT_ID=test-client.apps.googleusercontent.com",
        "APP_CORS_ALLOWED_ORIGINS=https://app.example.edu",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false"
})
@ActiveProfiles("prod")
class ProductionActuatorRuntimeTest {

    private static final int APP_PORT = freePort();
    private static final int MANAGEMENT_PORT = freePortExcept(APP_PORT);

    @DynamicPropertySource
    static void ports(DynamicPropertyRegistry registry) {
        registry.add("server.port", () -> APP_PORT);
        registry.add("MANAGEMENT_PORT", () -> MANAGEMENT_PORT);
    }

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void healthProbeWorksOnInternalManagementPort() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                actuatorUrl("/actuator/health"), String.class);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        String body = response.getBody() == null ? "" : response.getBody();
        assertFalse(body.contains("\"components\""), "Health must not expose component details");
        assertFalse(body.contains("\"details\""), "Health must not expose details");
    }

    @Test
    void infoIsNotAvailableOnManagementPort() {
        ResponseEntity<String> response = restTemplate.exchange(
                actuatorUrl("/actuator/info"), HttpMethod.GET, HttpEntity.EMPTY, String.class);
        assertTrue(response.getStatusCode() == HttpStatus.NOT_FOUND
                        || response.getStatusCode() == HttpStatus.FORBIDDEN
                        || response.getStatusCode() == HttpStatus.UNAUTHORIZED,
                "Info must be unavailable on the management port but was " + response.getStatusCode());
    }

    @Test
    void actuatorIsNotServedOnTheApplicationPort() {
        // The main application port must not expose actuator endpoints.
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health", String.class);
        assertTrue(response.getStatusCode() == HttpStatus.NOT_FOUND
                        || response.getStatusCode() == HttpStatus.UNAUTHORIZED
                        || response.getStatusCode() == HttpStatus.FORBIDDEN,
                "Actuator must not be reachable on the application port");
    }

    private static String actuatorUrl(String path) {
        return "http://127.0.0.1:" + MANAGEMENT_PORT + path;
    }

    private static int freePort() {
        try (ServerSocket socket = new ServerSocket(0)) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new IllegalStateException("Could not find a free port", e);
        }
    }

    private static int freePortExcept(int excluded) {
        Set<Integer> used = new HashSet<>();
        used.add(excluded);
        int port;
        do {
            port = freePort();
        } while (!used.add(port));
        return port;
    }
}
