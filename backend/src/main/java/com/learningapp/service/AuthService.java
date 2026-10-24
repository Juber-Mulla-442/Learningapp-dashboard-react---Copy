package com.learningapp.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.learningapp.dto.AuthRequest;
import com.learningapp.dto.AuthResponse;
import com.learningapp.dto.CurrentUserResponse;
import com.learningapp.dto.RegisterRequest;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.exception.UserAlreadyExistsException;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.UserRepository;
import com.learningapp.security.JwtTokenProvider;
import com.learningapp.service.validation.UniqueIdentifierChecker;
import com.learningapp.service.validation.ValidationUtils;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UniqueIdentifierChecker uniqueIdentifierChecker;

    public AuthService(AuthenticationManager authenticationManager,
                       UserRepository userRepository,
                       JwtTokenProvider jwtTokenProvider,
                       UserDetailsService userDetailsService,
                       PasswordEncoder passwordEncoder,
                       UniqueIdentifierChecker uniqueIdentifierChecker) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.uniqueIdentifierChecker = uniqueIdentifierChecker;
    }

    public AuthResponse login(AuthRequest authRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
        );

        UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
        String token = jwtTokenProvider.generateToken(userDetails.getUsername());

        return new AuthResponse(token);
    }

    public AuthResponse register(RegisterRequest request) {
        ValidationUtils.requireMatchingPasswords(request.getPassword(), request.getConfirmPassword());
        uniqueIdentifierChecker.requireFreeForSignUp(request.getUsername(), request.getEmail());

        User user = new User();
        user.setUsername(request.getUsername().trim());
        user.setName(request.getFirstName().trim() + " " + request.getLastName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setMobileNumber(request.getMobileNumber().trim());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(UserRole.USER);
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getUsername());
        return new AuthResponse(token);
    }

    public CurrentUserResponse getCurrentUser(String username) {
        User user = userRepository.findByUsername(username);
        if (user == null) {
            throw new ResourceNotFoundException("User not found.");
        }
        return new CurrentUserResponse(user);
    }
}
