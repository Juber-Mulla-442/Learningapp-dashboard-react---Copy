package com.learningapp;

import com.learningapp.exception.UserAlreadyExistsException;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.validation.UniqueIdentifierChecker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Phase 5 - Code quality, item B7: the shared uniqueness check.
 *
 * <p>The check now lives in one place, but the two account creation paths keep the different
 * email matching they have always had: the sign up form matches the email case sensitively and
 * the administration screen matches it without regard to case. These tests pin that difference
 * down, because it is behaviour the clients can see.
 */
@ExtendWith(MockitoExtension.class)
class UniqueIdentifierCheckerTests {

    @Mock private UserRepository userRepository;

    @InjectMocks private UniqueIdentifierChecker checker;

    @Test
    void signUpRejectsAUsernameThatIsAlreadyTaken() {
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> checker.requireFreeForSignUp("taken", "free@example.com"));

        assertEquals("Username is already in use.", exception.getMessage());
        verify(userRepository, never()).existsByEmail("free@example.com");
    }

    @Test
    void signUpRejectsAnEmailThatIsAlreadyTaken() {
        when(userRepository.existsByUsername("free")).thenReturn(false);
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> checker.requireFreeForSignUp("free", "taken@example.com"));

        assertEquals("Email is already in use.", exception.getMessage());
    }

    @Test
    void signUpMatchesTheEmailCaseSensitively() {
        when(userRepository.existsByUsername("free")).thenReturn(false);
        when(userRepository.existsByEmail("TAKEN@example.com")).thenReturn(false);

        assertDoesNotThrow(() -> checker.requireFreeForSignUp("free", "TAKEN@example.com"));

        verify(userRepository).existsByEmail("TAKEN@example.com");
        verify(userRepository, never()).existsByEmailIgnoreCase("TAKEN@example.com");
    }

    @Test
    void administrationRejectsAUsernameThatIsAlreadyTaken() {
        when(userRepository.existsByUsername("taken")).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> checker.requireFreeForAdministration("taken", "free@example.com"));

        assertEquals("Username is already in use.", exception.getMessage());
        verify(userRepository, never()).existsByEmailIgnoreCase("free@example.com");
    }

    @Test
    void administrationRejectsAnEmailThatIsAlreadyTakenWhateverItsCase() {
        when(userRepository.existsByUsername("free")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("taken@example.com")).thenReturn(true);

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> checker.requireFreeForAdministration("free", "taken@example.com"));

        assertEquals("Email is already in use.", exception.getMessage());
        verify(userRepository).existsByEmailIgnoreCase("taken@example.com");
        verify(userRepository, never()).existsByEmail("taken@example.com");
    }

    @Test
    void administrationAcceptsAUsernameAndAnEmailThatAreBothFree() {
        when(userRepository.existsByUsername("free")).thenReturn(false);
        when(userRepository.existsByEmailIgnoreCase("free@example.com")).thenReturn(false);

        assertDoesNotThrow(() -> checker.requireFreeForAdministration("free", "free@example.com"));
    }
}
