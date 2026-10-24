package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.PasswordResetToken;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.PasswordResetTokenRepository;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.PasswordResetNotifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PasswordResetApiTests {

    /**
     * Replaces the real notifier so the raw reset token can be captured and used by the test.
     */
    @TestConfiguration
    static class CapturingNotifierConfiguration {

        @Bean
        @Primary
        PasswordResetNotifier capturingPasswordResetNotifier() {
            return new PasswordResetNotifier(null, "no-reply@example.com", "") {
                @Override
                public boolean sendPasswordResetLink(String toEmail, String userName, String resetLink, boolean devMode) {
                    CapturedResetLink.set(resetLink);
                    return true;
                }
            };
        }
    }

    static final class CapturedResetLink {
        private static String value;

        static void set(String link) {
            value = link;
        }

        static String get() {
            return value;
        }

        static void clear() {
            value = null;
        }
    }

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordResetTokenRepository passwordResetTokenRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearData() {
        CapturedResetLink.clear();
        passwordResetTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void forgotPasswordAlwaysReportsSuccessAndStoresOnlyAHash() throws Exception {
        saveUser("reset-user", "reset-user@example.com");

        // An unknown email must not reveal whether the account exists.
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isNotEmpty());
        assertTrue(passwordResetTokenRepository.findAll().isEmpty());

        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"reset-user@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isNotEmpty());

        List<PasswordResetToken> tokens = passwordResetTokenRepository.findAll();
        assertEquals(1, tokens.size());
        PasswordResetToken token = tokens.get(0);
        assertNotNull(token.getUser());
        assertFalse(token.isUsed());
        assertNotNull(token.getExpiresAt());
        assertTrue(token.getExpiresAt().isAfter(Instant.now()));

        // Only a hash is persisted, never the raw token.
        String rawToken = rawTokenFromLink(CapturedResetLink.get());
        assertNotNull(rawToken);
        assertFalse(token.getTokenHash().equals(rawToken));
        assertFalse(token.getTokenHash().contains(rawToken));
    }

    @Test
    void resetPasswordWithAValidTokenChangesThePasswordAndInvalidatesTheToken() throws Exception {
        saveUser("reset-valid", "reset-valid@example.com");
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"reset-valid@example.com\"}"))
                .andExpect(status().isOk());

        String rawToken = rawTokenFromLink(CapturedResetLink.get());
        assertNotNull(rawToken);

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "token", rawToken,
                                "password", "brand-new-password",
                                "confirmPassword", "brand-new-password"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").isNotEmpty());

        User reloaded = userRepository.findByUsername("reset-valid");
        assertTrue(passwordEncoder.matches("brand-new-password", reloaded.getPassword()));

        // The token is single use.
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "token", rawToken,
                                "password", "another-password",
                                "confirmPassword", "another-password"))))
                .andExpect(status().isBadRequest());

        // The old password no longer works and the new one does.
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"reset-valid\",\"password\":\"password-for-reset-valid\"}"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"reset-valid\",\"password\":\"brand-new-password\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void resetPasswordRejectsMismatchedPasswordsUnknownTokensAndMissingFields() throws Exception {
        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"some-token\",\"password\":\"one-password\",\"confirmPassword\":\"other-password\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"does-not-exist\",\"password\":\"one-password\",\"confirmPassword\":\"one-password\"}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"token\":\"some-token\",\"password\":\"short\",\"confirmPassword\":\"short\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"password\":\"long-enough-password\",\"confirmPassword\":\"long-enough-password\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void expiredTokensAreRejected() throws Exception {
        saveUser("reset-expired", "reset-expired@example.com");
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"reset-expired@example.com\"}"))
                .andExpect(status().isOk());

        String rawToken = rawTokenFromLink(CapturedResetLink.get());
        assertNotNull(rawToken);

        PasswordResetToken token = passwordResetTokenRepository.findAll().get(0);
        token.setExpiresAt(Instant.now().minusSeconds(60));
        passwordResetTokenRepository.save(token);

        mockMvc.perform(post("/api/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "token", rawToken,
                                "password", "brand-new-password",
                                "confirmPassword", "brand-new-password"))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void forgotPasswordRequiresAnEmail() throws Exception {
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    private User saveUser(String username, String email) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setName(username);
        user.setPassword(passwordEncoder.encode("password-for-" + username));
        user.setRole(UserRole.USER);
        return userRepository.save(user);
    }

    private String rawTokenFromLink(String link) {
        if (link == null) {
            return null;
        }
        int index = link.indexOf("token=");
        return index < 0 ? null : link.substring(index + "token=".length());
    }
}
