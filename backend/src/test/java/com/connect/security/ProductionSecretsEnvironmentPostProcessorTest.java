package com.connect.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;

import com.connect.config.AuthProperties;
import com.connect.config.ProductionSecretsEnvironmentPostProcessor;
import com.connect.ConnectApplication;

class ProductionSecretsEnvironmentPostProcessorTest {

    @Test
    void prodRejectsBlankJwtSecretWithoutIncludingSecretsInError() {
        String dbPassword = "db-password-that-must-not-be-logged";
        StandardEnvironment environment = environment(Map.of(
                "spring.profiles.active", "prod",
                "JWT_SECRET", " ",
                "DB_PASSWORD", dbPassword,
                "GOOGLE_CLIENT_ID", "123.apps.googleusercontent.com"));

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> new ProductionSecretsEnvironmentPostProcessor().postProcessEnvironment(environment, null));

        assertFalse(error.getMessage().contains(dbPassword));
        assertTrue(error.getMessage().contains("JWT_SECRET"));
        assertTrue(error.getMessage().contains("secret manager"));
    }

    @Test
    void prodStartupStopsBeforeCreatingApplicationContextWhenJwtIsBlank() {
        String dbPassword = "must-not-appear-in-startup-error";
        StandardEnvironment environment = environment(Map.of(
                "JWT_SECRET", " ",
                "DB_PASSWORD", dbPassword,
                "GOOGLE_CLIENT_ID", "123.apps.googleusercontent.com"));
        environment.setActiveProfiles("prod");

        SpringApplication application = new SpringApplication(ConnectApplication.class);
        application.setEnvironment(environment);
        application.setWebApplicationType(WebApplicationType.NONE);
        RuntimeException error = assertThrows(RuntimeException.class, application::run);

        String messages = causeMessages(error);
        assertTrue(messages.contains("JWT_SECRET"));
        assertTrue(messages.contains("must not be blank"));
        assertFalse(messages.contains(dbPassword));
    }

    @Test
    void prodAcceptsValidRequiredSecrets() {
        StandardEnvironment environment = environment(Map.of(
                "spring.profiles.active", "prod",
                "JWT_SECRET", "this-is-a-valid-secret-with-more-than-32-characters",
                "DB_PASSWORD", "test-db-password",
                "GOOGLE_CLIENT_ID", "123.apps.googleusercontent.com"));

        assertDoesNotThrow(() -> new ProductionSecretsEnvironmentPostProcessor()
                .postProcessEnvironment(environment, null));
    }

    @Test
    void authPropertiesRedactsJwtSecretInToString() {
        String secret = "this-is-a-test-secret-that-must-stay-hidden";
        String rendered = new AuthProperties("public-client-id", "example.edu", secret, "./.jwt-secret", 3600).toString();

        assertFalse(rendered.contains(secret));
        assertTrue(rendered.contains("<redacted>"));
    }

    private StandardEnvironment environment(Map<String, Object> properties) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().addFirst(new MapPropertySource("test", properties));
        return environment;
    }

    private String causeMessages(Throwable error) {
        StringBuilder messages = new StringBuilder();
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause.getMessage() != null) {
                messages.append(cause.getMessage()).append('\n');
            }
        }
        return messages.toString();
    }
}
