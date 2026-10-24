package com.learningapp.service;

import com.learningapp.dto.UserDto;
import com.learningapp.dto.UserCreateRequest;
import com.learningapp.exception.ConflictException;
import com.learningapp.exception.UserAlreadyExistsException;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.validation.UniqueIdentifierChecker;
import com.learningapp.service.validation.ValidationUtils;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Service
public class UserService extends BaseService {

    private final UserRepository userRepository;
    private final ProgressRepository progressRepository;
    private final PasswordEncoder passwordEncoder;
    private final UniqueIdentifierChecker uniqueIdentifierChecker;

    public UserService(UserRepository userRepository,
                       ProgressRepository progressRepository,
                       PasswordEncoder passwordEncoder,
                       UniqueIdentifierChecker uniqueIdentifierChecker) {
        this.userRepository = userRepository;
        this.progressRepository = progressRepository;
        this.passwordEncoder = passwordEncoder;
        this.uniqueIdentifierChecker = uniqueIdentifierChecker;
    }

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserDto::from).collect(Collectors.toList());
    }

    public UserDto getUserById(Long id) {
        User user = requireFound(userRepository.findById(id), "User", id);
        return UserDto.from(user);
    }

    public UserDto createUser(UserCreateRequest request) {
        String username = ValidationUtils.trimToDefault(request.getUsername(), "");
        String email = ValidationUtils.trimToDefault(request.getEmail(), "").toLowerCase(Locale.ROOT);
        uniqueIdentifierChecker.requireFreeForAdministration(username, email);

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        return UserDto.from(userRepository.save(user));
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        User user = requireFound(userRepository.findById(id), "User", id);
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        return UserDto.from(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        List<User> administrators = userRepository.findAllByRoleForUpdate(UserRole.ADMIN);
        User user = requireFound(userRepository.findById(id), "User", id);
        if (user.getRole() == UserRole.ADMIN && administrators.size() <= 1) {
            throw new ConflictException("The last ADMIN account cannot be deleted.");
        }
        // The progress table stores plain user identifiers rather than foreign keys, so the
        // progress rows of the removed user are cleared explicitly.
        progressRepository.deleteAllByUserId(user.getId());
        userRepository.delete(user);
    }

    @Transactional
    public void updateRole(Long id, UserRole role) {
        ValidationUtils.requireNonNull(role, "A valid role is required.");
        List<User> administrators = userRepository.findAllByRoleForUpdate(UserRole.ADMIN);
        User user = requireFound(userRepository.findById(id), "User", id);
        if (user.getRole() == UserRole.ADMIN && role != UserRole.ADMIN && administrators.size() <= 1) {
            throw new ConflictException("The last ADMIN account cannot be demoted.");
        }
        user.setRole(role);
        userRepository.save(user);
    }
}
