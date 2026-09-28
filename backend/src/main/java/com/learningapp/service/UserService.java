package com.learningapp.service;

import com.learningapp.dto.UserDto;
import com.learningapp.dto.UserCreateRequest;
import com.learningapp.exception.ConflictException;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.exception.UserAlreadyExistsException;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public UserDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        return toDto(user);
    }

    public UserDto createUser(UserCreateRequest request) {
        String username = request.getUsername().trim();
        String email = request.getEmail().trim().toLowerCase(java.util.Locale.ROOT);
        if (userRepository.existsByUsername(username)) {
            throw new UserAlreadyExistsException("Username is already in use.");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new UserAlreadyExistsException("Email is already in use.");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setName(request.getName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        return toDto(userRepository.save(user));
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        return toDto(userRepository.save(user));
    }

    @Transactional
    public void deleteUser(Long id) {
        List<User> administrators = userRepository.findAllByRoleForUpdate(UserRole.ADMIN);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        if (user.getRole() == UserRole.ADMIN && administrators.size() <= 1) {
            throw new ConflictException("The last ADMIN account cannot be deleted.");
        }
        userRepository.delete(user);
    }

    @Transactional
    public void updateRole(Long id, UserRole role) {
        if (role == null) {
            throw new IllegalArgumentException("A valid role is required.");
        }
        List<User> administrators = userRepository.findAllByRoleForUpdate(UserRole.ADMIN);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + id));
        if (user.getRole() == UserRole.ADMIN && role != UserRole.ADMIN && administrators.size() <= 1) {
            throw new ConflictException("The last ADMIN account cannot be demoted.");
        }
        user.setRole(role);
        userRepository.save(user);
    }

    private UserDto toDto(User user) {
        return new UserDto(user.getId(), user.getUsername(), user.getEmail(), user.getName());
    }
}