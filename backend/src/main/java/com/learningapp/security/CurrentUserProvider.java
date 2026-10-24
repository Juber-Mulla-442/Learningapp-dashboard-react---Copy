package com.learningapp.security;

import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.User;
import com.learningapp.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Answers the questions the endpoints ask about the signed in user.
 *
 * <p>Two questions came up repeatedly in the controllers: who is this, and is this an
 * administrator? The answers were worked out inline each time, which meant the next controller
 * had to work them out again, slightly differently. They are answered here instead, so the rules
 * live in one place.
 *
 * <p>The behaviour is the behaviour the controllers had before: an administrator is a
 * {@code ROLE_ADMIN} authority, and a user with no matching account is reported as not found.
 */
@Component
public class CurrentUserProvider {

    /**
     * The authority an administrator carries.
     */
    private static final String ADMIN_AUTHORITY = "ROLE_ADMIN";

    private final UserRepository userRepository;

    public CurrentUserProvider(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Returns the account the authentication belongs to.
     *
     * @throws ResourceNotFoundException when no account carries that name
     */
    public User requireCurrentUser(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName());
        if (user == null) {
            throw new ResourceNotFoundException("User not found.");
        }
        return user;
    }

    /**
     * Returns the identifier of the account the authentication belongs to.
     *
     * @throws ResourceNotFoundException when no account carries that name
     */
    public Long requireCurrentUserId(Authentication authentication) {
        return requireCurrentUser(authentication).getId();
    }

    /**
     * Answers whether the authentication belongs to an administrator.
     */
    public boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> ADMIN_AUTHORITY.equals(authority.getAuthority()));
    }
}
