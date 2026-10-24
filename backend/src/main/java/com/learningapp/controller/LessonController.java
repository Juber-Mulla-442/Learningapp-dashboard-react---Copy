package com.learningapp.controller;

import com.learningapp.dto.LessonDto;
import com.learningapp.service.LessonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lessons")
@Tag(name = "Lessons", description = "The lessons a course is made of")
public class LessonController extends BaseController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping
    @Operation(summary = "List the lessons", description = "Returns every lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lessons were returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<List<LessonDto>> getAllLessons() {
        List<LessonDto> lessons = lessonService.getAllLessons();
        return ok(lessons);
    }

    /**
     * Returns the lessons that belong to a single course. Used by the course detail view so the
     * learner can see which lessons are part of a course without resolving each lesson's
     * {@code courseId}. The course has to exist.
     */
    @GetMapping("/by-course/{courseId}")
    @Operation(summary = "List the lessons of a course",
            description = "Returns the lessons that belong to a single course. The course has to exist.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lessons were returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no course with that id")
    })
    public ResponseEntity<List<LessonDto>> getLessonsByCourseId(
            @Parameter(description = "The id of the course") @PathVariable Long courseId) {
        List<LessonDto> lessons = lessonService.getLessonsByCourseId(courseId);
        return ok(lessons);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Read a lesson", description = "Returns a single lesson")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lesson was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no lesson with that id")
    })
    public ResponseEntity<LessonDto> getLessonById(@PathVariable Long id) {
        LessonDto lesson = lessonService.getLessonById(id);
        return ok(lesson);
    }

    @PostMapping
    @Operation(summary = "Create a lesson", description = "Creates a lesson in a course and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The lesson was created"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no course with that id")
    })
    public ResponseEntity<LessonDto> createLesson(@Valid @RequestBody LessonDto lessonDto) {
        LessonDto createdLesson = lessonService.createLesson(lessonDto);
        return created(createdLesson);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a lesson", description = "Updates a lesson and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The lesson was updated"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no lesson with that id")
    })
    public ResponseEntity<LessonDto> updateLesson(@PathVariable Long id, @Valid @RequestBody LessonDto lessonDto) {
        LessonDto updatedLesson = lessonService.updateLesson(id, lessonDto);
        return ok(updatedLesson);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a lesson",
            description = "Deletes a lesson together with the progress recorded for it")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The lesson was deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return noContent();
    }
}
