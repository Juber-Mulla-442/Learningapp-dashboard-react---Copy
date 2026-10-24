package com.learningapp.controller;

import com.learningapp.dto.QaidaLessonRequest;
import com.learningapp.dto.QaidaLessonResponse;
import com.learningapp.dto.QaidaSectionRequest;
import com.learningapp.dto.QaidaSectionResponse;
import com.learningapp.service.QaidaLessonService;
import com.learningapp.service.QaidaSectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.learningapp.dto.QaidaExerciseRequest;
import com.learningapp.dto.QaidaExerciseResponse;
import com.learningapp.service.QaidaExerciseService;

import java.util.List;

@RestController
@RequestMapping("/api/admin/qaida")
@Tag(name = "Qaida administration", description = "Managing the Qaida sections and lessons")
public class AdminQaidaController extends BaseController {
        private final QaidaSectionService sectionService;
        private final QaidaLessonService lessonService;
        private final QaidaExerciseService exerciseService;

        public AdminQaidaController(
                QaidaSectionService sectionService,
                QaidaLessonService lessonService,
                QaidaExerciseService exerciseService) {
        this.sectionService = sectionService;
        this.lessonService = lessonService;
        this.exerciseService = exerciseService;
        }

                @GetMapping("/lessons/{lessonId}/exercises")
        public ResponseEntity<List<QaidaExerciseResponse>> getExercisesForAdmin(
                @PathVariable Long lessonId) {
        return ok(exerciseService.getExercisesForAdmin(lessonId));
        }

        @PostMapping("/lessons/{lessonId}/exercises")
        public ResponseEntity<QaidaExerciseResponse> createExercise(
                @PathVariable Long lessonId,
                @Valid @RequestBody QaidaExerciseRequest request) {
        return created(exerciseService.createExercise(lessonId, request));
        }

        @PutMapping("/exercises/{exerciseId}")
        public ResponseEntity<QaidaExerciseResponse> updateExercise(
                @PathVariable Long exerciseId,
                @Valid @RequestBody QaidaExerciseRequest request) {
        return ok(exerciseService.updateExercise(exerciseId, request));
        }

        @DeleteMapping("/exercises/{exerciseId}")
        public ResponseEntity<Void> deleteExercise(@PathVariable Long exerciseId) {
        exerciseService.deleteExercise(exerciseId);
        return noContent();
        }

    @PostMapping("/sections")
    @Operation(summary = "Create a Qaida section", description = "Creates a Qaida section and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The section was created"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<QaidaSectionResponse> createSection(@Valid @RequestBody QaidaSectionRequest request) {
        return created(sectionService.createSection(request));
    }

    @PutMapping("/sections/{id}")
    @Operation(summary = "Update a Qaida section", description = "Updates a Qaida section and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The section was updated"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida section with that id")
    })
    public ResponseEntity<QaidaSectionResponse> updateSection(
            @PathVariable Long id, @Valid @RequestBody QaidaSectionRequest request) {
        return ok(sectionService.updateSection(id, request));
    }

    @DeleteMapping("/sections/{id}")
    @Operation(summary = "Delete a Qaida section", description = "Deletes a Qaida section")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The section was deleted"),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida section with that id")
    })
    public ResponseEntity<Void> deleteSection(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return noContent();
    }

    @GetMapping("/lessons")
    @Operation(summary = "List the lessons of a section",
            description = "Returns the Qaida lessons of a section, including the ones that are not published")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lessons were returned"),
            @ApiResponse(responseCode = "400", description = "The sectionId parameter is missing",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida section with that id")
    })
    public ResponseEntity<List<QaidaLessonResponse>> getLessonsForAdmin(@RequestParam Long sectionId) {
        return ok(lessonService.getLessonsForAdmin(sectionId));
    }

    @PostMapping("/lessons")
    @Operation(summary = "Create a Qaida lesson", description = "Creates a Qaida lesson and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The lesson was created"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida section with that id")
    })
    public ResponseEntity<QaidaLessonResponse> createLesson(@Valid @RequestBody QaidaLessonRequest request) {
        return created(lessonService.createLesson(request));
    }

    @PutMapping("/lessons/{id}")
    @Operation(summary = "Update a Qaida lesson", description = "Updates a Qaida lesson and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lesson was updated"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida lesson with that id")
    })
    public ResponseEntity<QaidaLessonResponse> updateLesson(
            @PathVariable Long id, @Valid @RequestBody QaidaLessonRequest request) {
        return ok(lessonService.updateLesson(id, request));
    }

    @DeleteMapping("/lessons/{id}")
    @Operation(summary = "Delete a Qaida lesson", description = "Deletes a Qaida lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The lesson was deleted"),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida lesson with that id")
    })
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return noContent();
    }
}
