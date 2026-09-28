package com.learningapp;

import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.AdminBootstrap;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AdminBootstrapTests {
    private static final String USERNAME = "initial-admin";
    private static final String EMAIL = "admin@example.com";
    private static final String PASSWORD = "test-admin-password";

    @Test
    void createsAdminWithBcryptPasswordWhenConfiguredAndNotPresent() {
        UserRepository userRepository = mock(UserRepository.class);
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase(EMAIL)).thenReturn(false);

        new AdminBootstrap(userRepository, passwordEncoder, USERNAME, EMAIL, PASSWORD)
                .run(new DefaultApplicationArguments());

        var savedUser = org.mockito.ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUser.capture());
        User admin = savedUser.getValue();
        assertEquals(USERNAME, admin.getUsername());
        assertEquals(EMAIL, admin.getEmail());
        assertEquals(UserRole.ADMIN, admin.getRole());
        assertNotEquals(PASSWORD, admin.getPassword());
        assertTrue(passwordEncoder.matches(PASSWORD, admin.getPassword()));
    }

    @Test
    void doesNothingWhenUsernameOrEmailAlreadyExists() {
        UserRepository usernameExistsRepository = mock(UserRepository.class);
        when(usernameExistsRepository.existsByUsername(USERNAME)).thenReturn(true);
        new AdminBootstrap(usernameExistsRepository, new BCryptPasswordEncoder(), USERNAME, EMAIL, PASSWORD)
                .run(new DefaultApplicationArguments());
        verify(usernameExistsRepository, never()).save(any(User.class));

        UserRepository emailExistsRepository = mock(UserRepository.class);
        when(emailExistsRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(emailExistsRepository.existsByEmailIgnoreCase(EMAIL)).thenReturn(true);
        new AdminBootstrap(emailExistsRepository, new BCryptPasswordEncoder(), USERNAME, EMAIL, PASSWORD)
                .run(new DefaultApplicationArguments());
        verify(emailExistsRepository, never()).save(any(User.class));
    }

    @Test
    void doesNothingWhenAnyBootstrapValueIsMissing() {
        UserRepository userRepository = mock(UserRepository.class);
        new AdminBootstrap(userRepository, new BCryptPasswordEncoder(), USERNAME, "", PASSWORD)
                .run(new DefaultApplicationArguments());
        verify(userRepository, never()).existsByUsername(any());
        verify(userRepository, never()).existsByEmailIgnoreCase(any());
        verify(userRepository, never()).save(any(User.class));
    }
}