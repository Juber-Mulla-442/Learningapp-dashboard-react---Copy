package com.learningapp.service.validation;

import com.learningapp.exception.UserAlreadyExistsException;
import com.learningapp.repository.UserRepository;
import org.springframework.stereotype.Component;

/**
 * Checks that a username and an email address are still free.
 *
 * <p>Two services create accounts, and each of them checked the same two things. The checks are
 * collected here, but they are not made identical: the sign up form and the administration
 * screen disagree about whether an email address is matched case sensitively, and that
 * difference is behaviour the clients can see, so it is preserved rather than smoothed away.
 *
 * <p>The wording of the two failures is the wording the services produced before.
 */
@Component
public class UniqueIdentifierChecker {

    private final UserRepository userRepository;

    public UniqueIdentifierChecker(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Requires the username to be free, and the email to be free.
     *
     * <p>The email is matched case sensitively, which is what the sign up form has always done.
     *
     * @throws UserAlreadyExistsException when the username or the email is already in use
     */
    public void requireFreeForSignUp(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username is already in use.");
        }
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("Email is already in use.");
        }
    }

    /**
     * Requires the username to be free, and the email to be free.
     *
     * <p>The email is matched without regard to case, which is what the administration screen
     * has always done.
     *
     * @throws UserAlreadyExistsException when the username or the email is already in use
     */
    public void requireFreeForAdministration(String username, String email) {
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username is already in use.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("Email is already in use.");
        }
    }
}
