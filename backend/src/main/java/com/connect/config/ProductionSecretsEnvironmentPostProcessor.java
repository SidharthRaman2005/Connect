package com.connect.config;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.Ordered;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Profiles;

/** Validates production secrets before Spring creates the datasource or services. */
public final class ProductionSecretsEnvironmentPostProcessor
        implements EnvironmentPostProcessor, Ordered {

    @Override
    public int getOrder() {
        // Run after config data and other environment post-processors have loaded.
        return Ordered.LOWEST_PRECEDENCE;
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        if (!environment.acceptsProfiles(Profiles.of("prod"))) {
            return;
        }

        List<String> errors = new ArrayList<>();
        String jwtSecret = environment.getProperty("JWT_SECRET");
        if (jwtSecret == null || jwtSecret.isBlank()) {
            errors.add("JWT_SECRET is required and must not be blank");
        } else if (jwtSecret.length() < 32) {
            errors.add("JWT_SECRET must contain at least 32 characters");
        }

        String databasePassword = environment.getProperty("DB_PASSWORD");
        if (databasePassword == null || databasePassword.isBlank()) {
            errors.add("DB_PASSWORD is required and must not be blank");
        }

        String googleClientId = environment.getProperty("GOOGLE_CLIENT_ID");
        if (googleClientId == null || googleClientId.isBlank()) {
            errors.add("GOOGLE_CLIENT_ID is required and must not be blank");
        } else if (!googleClientId.endsWith(".apps.googleusercontent.com")) {
            errors.add("GOOGLE_CLIENT_ID must be a Google OAuth web client ID");
        }

        if (!errors.isEmpty()) {
            throw new IllegalStateException("Production secret configuration is invalid: "
                    + String.join("; ", errors)
                    + ". Inject these values from your deployment secret manager and restart.");
        }
    }
}
