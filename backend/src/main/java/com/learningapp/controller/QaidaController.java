package com.learningapp.controller;

import com.learningapp.dto.QaidaLessonResponse;
import com.learningapp.dto.QaidaSectionResponse;
import com.learningapp.service.QaidaLessonService;
import com.learningapp.service.QaidaSectionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.learningapp.dto.QaidaExerciseLearnerResponse;
import com.learningapp.service.QaidaExerciseService;

import java.util.List;

@RestController
@RequestMapping("/api/qaida")
@Tag(name = "Qaida", description = "The published Qaida sections and lessons")
public class QaidaController extends BaseController {
        private final QaidaSectionService sectionService;
        private final QaidaLessonService lessonService;
        private final QaidaExerciseService exerciseService;

        public QaidaController(
                QaidaSectionService sectionService,
                QaidaLessonService lessonService,
                QaidaExerciseService exerciseService) {
        this.sectionService = sectionService;
        this.lessonService = lessonService;
        this.exerciseService = exerciseService;
        }


                @GetMapping("/lessons/{lessonId}/exercises")
        public ResponseEntity<List<QaidaExerciseLearnerResponse>> getPublishedExercises(
                @PathVariable Long lessonId) {
        return ok(exerciseService.getPublishedExercises(lessonId));
        }

        @GetMapping("/exercises/{exerciseId}")
        public ResponseEntity<QaidaExerciseLearnerResponse> getPublishedExercise(
                @PathVariable Long exerciseId) {
        return ok(exerciseService.getPublishedExercise(exerciseId));
        }


    @GetMapping("/sections")
    @Operation(summary = "List the Qaida sections", description = "Returns every Qaida section")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The sections were returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<List<QaidaSectionResponse>> getSections() {
        return ok(sectionService.getSections());
    }

    @GetMapping("/sections/{id}")
    @Operation(summary = "Read a Qaida section", description = "Returns a single Qaida section")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The section was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida section with that id")
    })
    public ResponseEntity<QaidaSectionResponse> getSection(@PathVariable Long id) {
        return ok(sectionService.getSection(id));
    }

    @GetMapping("/sections/{id}/lessons")
    @Operation(summary = "List the published lessons of a section",
            description = "Returns the published Qaida lessons of a single section")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lessons were returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no Qaida section with that id")
    })
    public ResponseEntity<List<QaidaLessonResponse>> getPublishedLessons(@PathVariable Long id) {
        return ok(lessonService.getPublishedLessons(id));
    }

    @GetMapping("/lessons/{id}")
    @Operation(summary = "Read a published Qaida lesson", description = "Returns a single published Qaida lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lesson was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no published Qaida lesson with that id")
    })
    public ResponseEntity<QaidaLessonResponse> getPublishedLesson(@PathVariable Long id) {
        return ok(lessonService.getPublishedLesson(id));
    }
}
