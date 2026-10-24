package com.learningapp;

import com.learningapp.security.JwtSecretProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 - Testing, item 1: the resolution of the JWT signing secret.
 *
 * <p>The provider resolves the secret from the environment, from a file, or by generating one.
 * Only the first path was covered before, and it is the one that matters most in production, so
 * the other two are covered here as well: a deployment that forgets to set the environment
 * variable must still come up with a working secret, and one that points at a file must read it.
 */
class JwtSecretProviderTests {

    /**
     * A configured secret is used as it is, and it is cached so the same value is returned on
     * every call.
     */
    @Test
    void aConfiguredSecretIsUsedAsItIs() {
        JwtSecretProvider provider = new JwtSecretProvider(
                "a-configured-secret-that-is-long-enough", ".jwt-secret-does-not-exist");

        assertEquals("a-configured-secret-that-is-long-enough", provider.getSecret());
        assertEquals("a-configured-secret-that-is-long-enough", provider.getSecret());
    }

    /**
     * A configured secret is trimmed, so a value that picked up a trailing newline from an
     * environment file still signs and verifies consistently.
     */
    @Test
    void aConfiguredSecretIsTrimmed() {
        JwtSecretProvider provider = new JwtSecretProvider(
                "  a-configured-secret-that-is-long-enough  ", ".jwt-secret-does-not-exist");

        assertEquals("a-configured-secret-that-is-long-enough", provider.getSecret());
    }

    /**
     * A secret that is only whitespace counts as no secret at all, so the provider falls through
     * to the file or to a generated one.
     */
    @Test
    void aBlankConfiguredSecretIsTreatedAsNoSecret() {
        JwtSecretProvider provider = new JwtSecretProvider("   ", ".jwt-secret-does-not-exist");

        String secret = provider.getSecret();

        assertNotNull(secret);
        assertNotEquals("", secret.trim());
    }

    /**
     * A null configured secret is treated the same way as a blank one.
     */
    @Test
    void aNullConfiguredSecretIsTreatedAsNoSecret() {
        JwtSecretProvider provider = new JwtSecretProvider(null, ".jwt-secret-does-not-exist");

        assertNotNull(provider.getSecret());
        assertTrue(provider.getSecret().length() > 0);
    }

    /**
     * When no secret is configured and no file can be read, a secret is generated so the
     * application still starts. The generated value is long enough to sign with.
     */
    @Test
    void aSecretIsGeneratedWhenThereIsNoConfiguredValueAndNoFile() {
        JwtSecretProvider provider = new JwtSecretProvider("", ".jwt-secret-does-not-exist");

        String secret = provider.getSecret();

        assertNotNull(secret);
        assertTrue(secret.length() >= 32,
                "A generated secret must be long enough to sign with, was " + secret.length() + ".");
    }

    /**
     * Two providers that both generate a secret do not produce the same value, so a restart
     * invalidates the tokens that were issued before it.
     */
    @Test
    void twoGeneratedSecretsAreNotTheSame() {
        JwtSecretProvider first = new JwtSecretProvider("", ".jwt-secret-does-not-exist");
        JwtSecretProvider second = new JwtSecretProvider("", ".jwt-secret-does-not-exist");

        assertNotEquals(first.getSecret(), second.getSecret());
    }

    /**
     * A secret held in a file is used when the environment does not supply one.
     */
    @Test
    void aSecretIsReadFromTheFileWhenTheEnvironmentHasNone(@TempDir Path directory) throws Exception {
        Path secretFile = directory.resolve("jwt-secret");
        Files.writeString(secretFile, "a-secret-held-in-a-file-that-is-long-enough",
                StandardCharsets.UTF_8);

        JwtSecretProvider provider = new JwtSecretProvider("", secretFile.toString());

        assertEquals("a-secret-held-in-a-file-that-is-long-enough", provider.getSecret());
    }

    /**
     * A file that holds only whitespace is treated as no secret, because an empty secret is
     * worse than a generated one.
     */
    @Test
    void aFileThatHoldsOnlyWhitespaceIsTreatedAsNoSecret(@TempDir Path directory) throws Exception {
        Path secretFile = directory.resolve("jwt-secret");
        Files.writeString(secretFile, "   \n  ", StandardCharsets.UTF_8);

        JwtSecretProvider provider = new JwtSecretProvider("", secretFile.toString());

        String secret = provider.getSecret();
        assertNotNull(secret);
        assertTrue(secret.length() >= 32);
    }

    /**
     * A file that does not exist is skipped and a secret is generated instead, so a deployment
     * that has not created the file yet still starts.
     */
    @Test
    void aFileThatDoesNotExistIsSkipped(@TempDir Path directory) {
        JwtSecretProvider provider = new JwtSecretProvider("", directory.resolve("absent").toString());

        String secret = provider.getSecret();
        assertNotNull(secret);
        assertTrue(secret.length() >= 32);
    }

    /**
     * The signing key is derived from the resolved secret, and it is the same key on every call.
     */
    @Test
    void theSigningKeyIsDerivedFromTheResolvedSecret() {
        JwtSecretProvider provider = new JwtSecretProvider(
                "a-configured-secret-that-is-long-enough", ".jwt-secret-does-not-exist");

        assertNotNull(provider.getSigningKey());
        assertEquals(provider.getSigningKey(), provider.getSigningKey());
    }

    /**
     * A secret that is too short is still used, because refusing to start would be worse than
     * signing with it, but it is logged as a warning.
     */
    @Test
    void aShortSecretIsStillUsed() {
        JwtSecretProvider provider = new JwtSecretProvider("short", ".jwt-secret-does-not-exist");

        assertEquals("short", provider.getSecret());
    }
}
