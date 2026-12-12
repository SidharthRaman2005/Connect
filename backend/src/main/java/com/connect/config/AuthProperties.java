package com.connect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Authentication configuration bound from the {@code app.auth.*} properties.
 *
 * @param googleClientId       the Google OAuth client ID accepted as the
 *                             ID-token audience; must match the frontend's
 * @param allowedEmailDomain   the only email domain permitted to sign in
 * @param jwtSecret            HMAC signing key for session JWTs; if blank, a
 *                             persistent local key file is used instead
 * @param jwtSecretFile        where the fallback dev signing key is stored
 * @param jwtExpirationSeconds session JWT lifetime in seconds
 */
@ConfigurationProperties(prefix = "app.auth")
public record AuthProperties(
        String googleClientId,
        String allowedEmailDomain,
        String jwtSecret,
        String jwtSecretFile,
        long jwtExpirationSeconds) {

    /** Do not expose key material if this configuration object is logged. */
    @Override
    public String toString() {
        return "AuthProperties[googleClientId=" + googleClientId
                + ", allowedEmailDomain=" + allowedEmailDomain
                + ", jwtSecret=<redacted>"
                + ", jwtSecretFile=" + jwtSecretFile
                + ", jwtExpirationSeconds=" + jwtExpirationSeconds + "]";
    }
}
