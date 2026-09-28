package com.learningapp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.learningapp.dto.ProgressDto;
import com.learningapp.dto.ProgressUpdateRequest;
import com.learningapp.service.ProgressService;
import com.learningapp.model.User;
import com.learningapp.repository.UserRepository;
import com.learningapp.exception.ResourceNotFoundException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    @Autowired
    private ProgressService progressService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<List<ProgressDto>> getProgressByUserId(@PathVariable Long userId, Authentication authentication) {
        requireOwnerOrAdmin(userId, authentication);
        List<ProgressDto> progressList = progressService.getProgressByUserId(userId);
        return ResponseEntity.ok(progressList);
    }

    @PostMapping
    public ResponseEntity<ProgressDto> createProgress(@Valid @RequestBody ProgressDto progressDto, Authentication authentication) {
        if (!isAdmin(authentication)) {
            progressDto.setUserId(currentUserId(authentication));
        }
        ProgressDto createdProgress = progressService.createProgress(progressDto);
        return ResponseEntity.status(201).body(createdProgress);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProgressDto> updateProgress(@PathVariable Long id, @Valid @RequestBody ProgressUpdateRequest request, Authentication authentication) {
        ProgressDto existing = progressService.getProgressById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Progress not found.");
        }
        requireOwnerOrAdmin(existing.getUserId(), authentication);
        ProgressDto updatedProgress = progressService.updateProgress(id, request);
        return ResponseEntity.ok(updatedProgress);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProgress(@PathVariable Long id, Authentication authentication) {
        ProgressDto existing = progressService.getProgressById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Progress not found.");
        }
        requireOwnerOrAdmin(existing.getUserId(), authentication);
        progressService.deleteProgress(id);
        return ResponseEntity.noContent().build();
    }

    private void requireOwnerOrAdmin(Long userId, Authentication authentication) {
        if (!isAdmin(authentication) && !currentUserId(authentication).equals(userId)) {
            throw new AccessDeniedException("Progress belongs to another user.");
        }
    }

    private Long currentUserId(Authentication authentication) {
        User user = userRepository.findByUsername(authentication.getName());
        if (user == null) {
            throw new ResourceNotFoundException("User not found.");
        }
        return user.getId();
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}