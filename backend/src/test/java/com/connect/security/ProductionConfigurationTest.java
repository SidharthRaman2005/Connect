package com.connect.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.boot.env.YamlPropertySourceLoader;
import org.springframework.core.env.PropertySource;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.util.List;

import com.connect.config.WebConfig;

@SpringBootTest(properties = {
        "DB_URL=jdbc:h2:mem:prod-config-test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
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
@AutoConfigureMockMvc
@ActiveProfiles("prod")
class ProductionConfigurationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void devEndpointsAreNotRegisteredInProduction() throws Exception {
        mockMvc.perform(get("/api/dev/seed"))
                .andExpect(status().isNotFound());
    }

    @Test
    void corsDoesNotAllowAnUnknownOrigin() throws Exception {
        mockMvc.perform(options("/api/health")
                        .header("Origin", "https://untrusted.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void corsAllowsConfiguredExplicitOriginWithCredentials() throws Exception {
        mockMvc.perform(options("/api/health")
                        .header("Origin", "https://app.example.edu")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://app.example.edu"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void corsRejectsWildcardConfiguration() {
        assertThrows(IllegalArgumentException.class,
                () -> new WebConfig(new String[] {"*"}, "uploads"));
    }

    @Test
    void productionActuatorConfigExposesOnlyHealthAndBindsToLoopbackPort() throws IOException {
        List<PropertySource<?>> sources = new YamlPropertySourceLoader()
                .load("application-prod", new ClassPathResource("application-prod.yml"));
        org.springframework.util.PropertyPlaceholderHelper helper =
                new org.springframework.util.PropertyPlaceholderHelper("${", "}", ":", false);

        String exposure = value(sources, "management.endpoints.web.exposure.include");
        String details = value(sources, "management.endpoint.health.show-details");
        String port = helper.replacePlaceholders(value(sources, "management.server.port"), key -> null);
        String address = helper.replacePlaceholders(value(sources, "management.server.address"), key -> null);

        assertEquals("health", exposure, "Only health should be exposed in production");
        assertEquals("never", details, "Health details must be hidden in production");
        assertEquals("9090", port, "Actuator must use a separate management port");
        assertEquals("127.0.0.1", address, "Actuator must bind to loopback only");
    }

    private static String value(List<PropertySource<?>> sources, String key) {
        return sources.stream()
                .map(source -> source.getProperty(key))
                .filter(value -> value != null)
                .map(String::valueOf)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Missing property: " + key));
    }
}
