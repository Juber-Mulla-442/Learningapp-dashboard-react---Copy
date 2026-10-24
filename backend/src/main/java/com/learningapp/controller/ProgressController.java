package com.learningapp.controller;

import com.learningapp.dto.ProgressDto;
import com.learningapp.dto.ProgressUpdateRequest;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.security.CurrentUserProvider;
import com.learningapp.service.ProgressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/progress")
@Tag(name = "Progress", description = "How far a learner has got through a lesson")
public class ProgressController extends BaseController {

    private final ProgressService progressService;
    private final CurrentUserProvider currentUserProvider;

    public ProgressController(ProgressService progressService, CurrentUserProvider currentUserProvider) {
        this.progressService = progressService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/{userId}")
    @Operation(summary = "List the progress of a user",
            description = "Returns the progress a user has made across every lesson. A user may only read their own progress.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The progress was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The progress belongs to another user",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<List<ProgressDto>> getProgressByUserId(@PathVariable Long userId, Authentication authentication) {
        requireOwnerOrAdmin(userId, authentication);
        List<ProgressDto> progressList = progressService.getProgressByUserId(userId);
        return ok(progressList);
    }

    /**
     * Returns the progress a user has made across a single course, derived from the lessons the
     * course contains. The path is scoped under the user so the same ownership rules as
     * {@code /api/progress/{userId}} apply.
     */
    @GetMapping("/{userId}/course/{courseId}")
    @Operation(summary = "List the progress of a user within one course",
            description = "Returns the progress a user has made across the lessons of a single course. "
                    + "A user may only read their own progress.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The progress was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The progress belongs to another user",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<List<ProgressDto>> getProgressByUserIdAndCourseId(
            @PathVariable Long userId, @PathVariable Long courseId, Authentication authentication) {
        requireOwnerOrAdmin(userId, authentication);
        List<ProgressDto> progressList = progressService.getProgressByUserIdAndCourseId(userId, courseId);
        return ok(progressList);
    }

    @PostMapping
    @Operation(summary = "Record progress",
            description = "Records the progress of a user in a lesson. A learner records their own progress, "
                    + "an administrator may record it for any user.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The progress was recorded"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no user or no lesson with that id"),
            @ApiResponse(responseCode = "409", description = "Progress was already recorded for this user and lesson",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<ProgressDto> createProgress(@Valid @RequestBody ProgressDto progressDto, Authentication authentication) {
        if (!currentUserProvider.isAdmin(authentication)) {
            progressDto.setUserId(currentUserProvider.requireCurrentUserId(authentication));
        }
        ProgressDto createdProgress = progressService.createProgress(progressDto);
        return created(createdProgress);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update the progress", description = "Updates the recorded progress of a lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The progress was updated"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The progress belongs to another user",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no progress with that id")
    })
    public ResponseEntity<ProgressDto> updateProgress(@PathVariable Long id, @Valid @RequestBody ProgressUpdateRequest request, Authentication authentication) {
        ProgressDto existing = progressService.getProgressById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Progress not found.");
        }
        requireOwnerOrAdmin(existing.getUserId(), authentication);
        ProgressDto updatedProgress = progressService.updateProgress(id, request);
        return ok(updatedProgress);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete the progress", description = "Removes the recorded progress of a lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The progress was deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The progress belongs to another user",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no progress with that id")
    })
    public ResponseEntity<Void> deleteProgress(@PathVariable Long id, Authentication authentication) {
        ProgressDto existing = progressService.getProgressById(id);
        if (existing == null) {
            throw new ResourceNotFoundException("Progress not found.");
        }
        requireOwnerOrAdmin(existing.getUserId(), authentication);
        progressService.deleteProgress(id);
        return noContent();
    }

    private void requireOwnerOrAdmin(Long userId, Authentication authentication) {
        if (!currentUserProvider.isAdmin(authentication)
                && !currentUserProvider.requireCurrentUserId(authentication).equals(userId)) {
            throw new AccessDeniedException("Progress belongs to another user.");
        }
    }
}
