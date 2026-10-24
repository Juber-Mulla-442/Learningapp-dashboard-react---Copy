package com.learningapp.service;

import com.learningapp.dto.ForgotPasswordRequest;
import com.learningapp.dto.ResetPasswordRequest;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.PasswordResetToken;
import com.learningapp.model.User;
import com.learningapp.repository.PasswordResetTokenRepository;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.validation.ValidationUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

/**
 * Handles the password recovery flow.
 *
 * <p>Security properties of this service:
 * <ul>
 *   <li>Only a hash of the reset token is stored, so a database leak cannot be replayed.</li>
 *   <li>Tokens expire after a configurable number of minutes and are single use.</li>
 *   <li>{@link #requestReset} always reports success, whether or not the email is known.
 *       This prevents the endpoint from being used to enumerate registered accounts.</li>
 * </ul>
 */
@Service
public class PasswordResetService {

    private static final Logger LOGGER = LoggerFactory.getLogger(PasswordResetService.class);

    private static final int TOKEN_BYTES = 32;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordResetNotifier notifier;
    private final SecureRandom secureRandom = new SecureRandom();

    private final String baseUrl;
    private final Duration tokenTtl;
    private final boolean devMode;
    private final int maxActiveTokensPerUser;

    public PasswordResetService(
            UserRepository userRepository,
            PasswordResetTokenRepository passwordResetTokenRepository,
            PasswordEncoder passwordEncoder,
            PasswordResetNotifier notifier,
            @Value("${app.password-reset.base-url:http://localhost:3000}") String baseUrl,
            @Value("${app.password-reset.token-ttl-minutes:30}") long tokenTtlMinutes,
            @Value("${app.password-reset.dev-mode:false}") boolean devMode,
            @Value("${app.password-reset.max-active-tokens-per-user:3}") int maxActiveTokensPerUser) {
        this.userRepository = userRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.notifier = notifier;
        this.baseUrl = baseUrl == null ? "" : baseUrl.replaceAll("/+$", "");
        this.tokenTtl = Duration.ofMinutes(Math.max(tokenTtlMinutes, 1));
        this.devMode = devMode;
        this.maxActiveTokensPerUser = Math.max(maxActiveTokensPerUser, 1);
    }

    /**
     * Starts the recovery flow for the supplied email address.
     *
     * <p>Always completes successfully so the endpoint cannot be used to discover which email
     * addresses are registered.
     */
    @Transactional
    public void requestReset(ForgotPasswordRequest request) {
        String email = request.getEmail() == null ? "" : request.getEmail().trim().toLowerCase();
        if (!StringUtils.hasText(email)) {
            return;
        }

        Optional<User> maybeUser = userRepository.findByEmailIgnoreCase(email);
        if (maybeUser.isEmpty()) {
            LOGGER.info("Password reset requested for an unknown email address. No action taken.");
            return;
        }

        User user = maybeUser.get();
        passwordResetTokenRepository.deleteAllByUser_Id(user.getId());

        String rawToken = generateToken();
        Instant now = Instant.now();
        PasswordResetToken token = new PasswordResetToken(
                user, hashToken(rawToken), now.plus(tokenTtl), now);
        passwordResetTokenRepository.save(token);

        pruneOldTokens(user.getId());

        String link = baseUrl + "/reset-password?token=" + rawToken;
        notifier.sendPasswordResetLink(user.getEmail(), user.getName(), link, devMode);
    }

    /**
     * Completes the recovery flow by setting a new password for the user owning the token.
     */
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        ValidationUtils.requireMatchingPasswords(request.getPassword(), request.getConfirmPassword());

        String rawToken = request.getToken() == null ? "" : request.getToken().trim();
        ValidationUtils.requireNonBlank(rawToken, "A reset token is required.");

        PasswordResetToken token = passwordResetTokenRepository.findByTokenHash(hashToken(rawToken))
                .orElseThrow(() -> new ResourceNotFoundException("This password reset link is not valid."));

        if (token.isUsed()) {
            throw new IllegalArgumentException("This password reset link has already been used.");
        }

        if (token.isExpired(Instant.now())) {
            throw new IllegalArgumentException("This password reset link has expired. Please request a new one.");
        }

        User user = token.getUser();
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        token.setUsedAt(Instant.now());
        passwordResetTokenRepository.save(token);
        // The used token is kept so that replaying it is reported as "already used" rather than
        // as an unknown token. Any other outstanding token for this user is discarded.
        passwordResetTokenRepository.deleteAllByUser_IdAndIdNot(user.getId(), token.getId());
    }

    private void pruneOldTokens(Long userId) {
        List<PasswordResetToken> tokens = passwordResetTokenRepository.findAllByUser_IdOrderByCreatedAtDesc(userId);
        if (tokens.size() <= maxActiveTokensPerUser) {
            return;
        }
        for (int index = maxActiveTokensPerUser; index < tokens.size(); index++) {
            passwordResetTokenRepository.delete(tokens.get(index));
        }
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available on this platform.", exception);
        }
    }
}
