package com.learningapp;

import com.learningapp.dto.UserCreateRequest;
import com.learningapp.dto.UserDto;
import com.learningapp.exception.ConflictException;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.exception.UserAlreadyExistsException;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.UserService;
import com.learningapp.service.validation.UniqueIdentifierChecker;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Phase 4 - Testing, item 1: the user service, covered in isolation.
 *
 * <p>The integration tests already cover the happy paths through the API. These tests cover the
 * guards the service applies before it touches the database: the uniqueness checks on creation,
 * the protection of the last administrator, and the role change rules.
 */
@ExtendWith(MockitoExtension.class)
class UserServiceUnitTests {

    @Mock private UserRepository userRepository;
    @Mock private ProgressRepository progressRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private UniqueIdentifierChecker uniqueIdentifierChecker;

    @InjectMocks private UserService userService;

    @Test
    void creatingAUserRejectsAUsernameThatIsAlreadyTaken() {
        doThrow(new UserAlreadyExistsException("Username is already in use."))
                .when(uniqueIdentifierChecker).requireFreeForAdministration("taken", "new@example.com");

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> userService.createUser(createRequest("taken", "new@example.com")));

        assertEquals("Username is already in use.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void creatingAUserRejectsAnEmailThatIsAlreadyTakenWhateverItsCase() {
        doThrow(new UserAlreadyExistsException("Email is already in use."))
                .when(uniqueIdentifierChecker).requireFreeForAdministration("free", "taken@example.com");

        UserAlreadyExistsException exception = assertThrows(UserAlreadyExistsException.class,
                () -> userService.createUser(createRequest("free", "TAKEN@example.com")));

        assertEquals("Email is already in use.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void aCreatedUserAlwaysGetsTheLearnerRoleAndALoweredEmail() {
        when(passwordEncoder.encode("password-1")).thenReturn("hashed-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(42L);
            return saved;
        });

        UserDto created = userService.createUser(createRequest("newcomer", "Newcomer@Example.COM"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        User saved = captor.getValue();
        assertEquals(UserRole.USER, saved.getRole());
        assertEquals("newcomer@example.com", saved.getEmail());
        assertEquals("hashed-password", saved.getPassword());
        assertEquals("newcomer@example.com", created.getEmail());
    }

    @Test
    void aUsernameIsTrimmedBeforeItIsStored() {
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.createUser(createRequest("  trimmed  ", "trimmed@example.com"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals("trimmed", captor.getValue().getUsername());
    }

    @Test
    void updatingAUserThatDoesNotExistIsReportedAsNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUser(999L, new UserDto()));

        assertEquals("User not found with id 999", exception.getMessage());
    }

    @Test
    void deletingTheLastAdministratorIsRefused() {
        User admin = new User();
        admin.setId(7L);
        admin.setRole(UserRole.ADMIN);
        when(userRepository.findAllByRoleForUpdate(UserRole.ADMIN)).thenReturn(List.of(admin));
        when(userRepository.findById(7L)).thenReturn(Optional.of(admin));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> userService.deleteUser(7L));

        assertEquals("The last ADMIN account cannot be deleted.", exception.getMessage());
        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void deletingALearnerIsAllowedEvenWhenTheyAreTheOnlyLearner() {
        User learner = new User();
        learner.setId(8L);
        learner.setRole(UserRole.USER);
        when(userRepository.findAllByRoleForUpdate(UserRole.ADMIN)).thenReturn(List.of());
        when(userRepository.findById(8L)).thenReturn(Optional.of(learner));

        userService.deleteUser(8L);

        verify(progressRepository).deleteAllByUserId(8L);
        verify(userRepository).delete(learner);
    }

    @Test
    void deletingAnAdministratorWhileAnotherOneRemainsClearsItsProgressAndTheUser() {
        User admin = new User();
        admin.setId(7L);
        admin.setRole(UserRole.ADMIN);
        when(userRepository.findAllByRoleForUpdate(UserRole.ADMIN)).thenReturn(List.of(admin, new User()));
        when(userRepository.findById(7L)).thenReturn(Optional.of(admin));

        userService.deleteUser(7L);

        verify(progressRepository).deleteAllByUserId(7L);
        verify(userRepository).delete(admin);
    }

    @Test
    void demotingTheLastAdministratorIsRefused() {
        User admin = new User();
        admin.setId(7L);
        admin.setRole(UserRole.ADMIN);
        when(userRepository.findAllByRoleForUpdate(UserRole.ADMIN)).thenReturn(List.of(admin));
        when(userRepository.findById(7L)).thenReturn(Optional.of(admin));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> userService.updateRole(7L, UserRole.USER));

        assertEquals("The last ADMIN account cannot be demoted.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void demotingAnAdministratorWhileAnotherOneRemainsIsAllowed() {
        User admin = new User();
        admin.setId(7L);
        admin.setRole(UserRole.ADMIN);
        when(userRepository.findAllByRoleForUpdate(UserRole.ADMIN)).thenReturn(List.of(admin, new User()));
        when(userRepository.findById(7L)).thenReturn(Optional.of(admin));

        userService.updateRole(7L, UserRole.USER);

        verify(userRepository).save(admin);
        assertEquals(UserRole.USER, admin.getRole());
    }

    @Test
    void aRoleChangeToTheSameRoleIsAccepted() {
        User admin = new User();
        admin.setId(7L);
        admin.setRole(UserRole.ADMIN);
        when(userRepository.findAllByRoleForUpdate(UserRole.ADMIN)).thenReturn(List.of(admin, new User()));
        when(userRepository.findById(7L)).thenReturn(Optional.of(admin));

        userService.updateRole(7L, UserRole.ADMIN);

        verify(userRepository).save(admin);
    }

    @Test
    void aMissingRoleIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> userService.updateRole(7L, null));

        assertEquals("A valid role is required.", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void readingAUserThatDoesNotExistIsReportedAsNotFound() {
        when(userRepository.findById(5L)).thenReturn(Optional.empty());

        assertEquals("User not found with id 5",
                assertThrows(ResourceNotFoundException.class, () -> userService.getUserById(5L)).getMessage());
    }

    @Test
    void theUserResponseNeverCarriesThePassword() {
        User user = new User();
        user.setId(3L);
        user.setUsername("reader");
        user.setEmail("reader@example.com");
        user.setName("A Reader");
        user.setPassword("a-hashed-password");
        when(userRepository.findById(3L)).thenReturn(Optional.of(user));

        UserDto dto = userService.getUserById(3L);

        assertEquals(3L, dto.getId());
        assertEquals("reader", dto.getUsername());
        assertEquals("reader@example.com", dto.getEmail());
        assertEquals("A Reader", dto.getName());
    }

    @Test
    void everyUserIsListed() {
        User user = new User();
        user.setId(1L);
        user.setUsername("listed");
        when(userRepository.findAll()).thenReturn(List.of(user));

        assertEquals(1, userService.getAllUsers().size());
    }

    private UserCreateRequest createRequest(String username, String email) {
        UserCreateRequest request = new UserCreateRequest();
        request.setUsername(username);
        request.setEmail(email);
        request.setName("A Name");
        request.setPassword("password-1");
        return request;
    }
}
