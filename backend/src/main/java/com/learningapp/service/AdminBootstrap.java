package com.learningapp.service;

import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Locale;

/**
 * Creates the bootstrap ADMIN account at startup when one is configured through the environment.
 *
 * <p>The account is only created when the username and email are not already taken, so restarting
 * the application never resets an existing administrator's password or role.
 */
@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminBootstrap.class);

    /**
     * Minimum accepted length for the bootstrap password. Defaults to 0, which keeps the original
     * behaviour of accepting any non-blank password. Set ADMIN_PASSWORD_MIN_LENGTH to enforce a
     * stronger policy in environments that control these environment variables.
     */
    @Value("${ADMIN_PASSWORD_MIN_LENGTH:0}")
    private int minPasswordLength;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminEmail;
    private final String adminPassword;

    @Autowired
    public AdminBootstrap(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_USERNAME:}") String adminUsername,
            @Value("${ADMIN_EMAIL:}") String adminEmail,
            @Value("${ADMIN_PASSWORD:}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(adminUsername)
                || !StringUtils.hasText(adminEmail)
                || !StringUtils.hasText(adminPassword)) {
            return;
        }

        String username = adminUsername.trim();
        String email = adminEmail.trim().toLowerCase(Locale.ROOT);

        if (minPasswordLength > 0 && adminPassword.length() < minPasswordLength) {
            LOGGER.warn("ADMIN_PASSWORD is shorter than the configured minimum of {} characters. "
                    + "The bootstrap administrator was not created.", minPasswordLength);
            return;
        }

        if (userRepository.existsByUsername(username) || userRepository.existsByEmailIgnoreCase(email)) {
            LOGGER.info("Bootstrap administrator skipped: an account with username '{}' or email '{}' already exists.",
                    username, email);
            return;
        }

        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(UserRole.ADMIN);
        userRepository.save(admin);

        LOGGER.info("Bootstrap administrator '{}' created with the ADMIN role.", username);
    }
}
