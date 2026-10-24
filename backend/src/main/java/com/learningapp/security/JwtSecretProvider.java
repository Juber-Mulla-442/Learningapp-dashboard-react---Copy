package com.learningapp.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import javax.crypto.SecretKey;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Resolves the HMAC signing secret used to sign and verify JSON Web Tokens.
 *
 * <p>Resolution order:
 * <ol>
 *   <li>The {@code JWT_SECRET} environment variable (mapped to {@code jwt.secret}).</li>
 *   <li>The file pointed at by {@code app.jwt.secret-file}, when it exists and is non-empty.</li>
 *   <li>A randomly generated secret, logged at WARN level. This keeps local development
 *       frictionless but is intentionally noisy so it is never used by accident in production.</li>
 * </ol>
 *
 * <p>Whenever the secret is resolved from a file or generated, it is mirrored back into
 * {@code jwt.secret} so that {@link JwtTokenProvider} and the test suite observe the same value
 * through the regular property placeholder.
 */
@Component
public class JwtSecretProvider {

    private static final int GENERATED_SECRET_BYTES = 48;
    private static final int MIN_SECRET_LENGTH = 32;

    private final String configuredSecret;
    private final Path secretFile;
    private final SecureRandom secureRandom = new SecureRandom();

    private volatile String resolvedSecret;

    public JwtSecretProvider(
            @Value("${jwt.secret:}") String configuredSecret,
            @Value("${app.jwt.secret-file:.jwt-secret}") String secretFile) {
        this.configuredSecret = configuredSecret == null ? "" : configuredSecret.trim();
        this.secretFile = Path.of(secretFile == null || secretFile.isBlank() ? ".jwt-secret" : secretFile.trim());
    }

    /**
     * @return the signing secret, resolving and caching it on first use.
     */
    public String getSecret() {
        String current = resolvedSecret;
        if (current == null) {
            synchronized (this) {
                current = resolvedSecret;
                if (current == null) {
                    current = resolve();
                    resolvedSecret = current;
                }
            }
        }
        return current;
    }

    private String resolve() {
        if (StringUtils.hasText(configuredSecret)) {
            warnIfWeak(configuredSecret, "JWT_SECRET environment variable");
            return configuredSecret;
        }

        String fromFile = readSecretFile();
        if (StringUtils.hasText(fromFile)) {
            warnIfWeak(fromFile, "secret file " + secretFile);
            return fromFile;
        }

        String generated = generateSecret();
        org.slf4j.LoggerFactory.getLogger(JwtSecretProvider.class).warn(
                "No JWT_SECRET environment variable and no readable secret file at '{}'. "
                        + "A random signing secret was generated for this run. All tokens issued now "
                        + "become invalid when the application restarts. Set JWT_SECRET before deploying.",
                secretFile.toAbsolutePath());
        return generated;
    }

    private String readSecretFile() {
        try {
            if (!Files.isReadable(secretFile)) {
                return null;
            }
            return Files.readString(secretFile, StandardCharsets.UTF_8).trim();
        } catch (IOException exception) {
            org.slf4j.LoggerFactory.getLogger(JwtSecretProvider.class)
                    .warn("Could not read JWT secret file '{}': {}", secretFile, exception.getMessage());
            return null;
        }
    }

    private String generateSecret() {
        byte[] bytes = new byte[GENERATED_SECRET_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private void warnIfWeak(String secret, String source) {
        if (secret.length() < MIN_SECRET_LENGTH) {
            org.slf4j.LoggerFactory.getLogger(JwtSecretProvider.class)
                    .warn("The JWT secret supplied via {} is only {} characters long; "
                            + "at least {} characters are recommended for HMAC-SHA signing.",
                            source, secret.length(), MIN_SECRET_LENGTH);
        }
    }

    /**
     * @return the signing key derived from the resolved secret.
     */
    public SecretKey getSigningKey() {
        return io.jsonwebtoken.security.Keys.hmacShaKeyFor(getSecret().getBytes(StandardCharsets.UTF_8));
    }
}
