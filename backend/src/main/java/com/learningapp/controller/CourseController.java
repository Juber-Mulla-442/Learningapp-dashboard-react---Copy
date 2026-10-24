package com.learningapp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.learningapp.dto.CourseDto;
import com.learningapp.service.CourseService;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Courses and the lessons they contain")
public class CourseController extends BaseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    /**
     * Returns every course.
     *
     * <p>{@code ?include=lessons} adds the full lesson objects to each course. Without it the
     * response carries only the lesson identifiers, exactly as before.
     */
    @GetMapping
    @Operation(summary = "List the courses",
            description = "Returns every course. Add ?include=lessons to also receive the full lesson objects of each course.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The courses were returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<List<CourseDto>> getAllCourses(
            @Parameter(description = "Comma separated list of the extra data to include, for example 'lessons'")
            @RequestParam(name = "include", defaultValue = "") String include) {
        List<CourseDto> courses = courseService.getAllCourses(includesLessons(include));
        return ok(courses);
    }

    /**
     * Returns a single course.
     *
     * <p>{@code ?include=lessons} adds the full lesson objects to the response. Without it the
     * response carries only the lesson identifiers, exactly as before.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Read a course",
            description = "Returns a single course. Add ?include=lessons to also receive its full lesson objects.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The course was returned"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no course with that id")
    })
    public ResponseEntity<CourseDto> getCourseById(
            @Parameter(description = "The id of the course") @PathVariable Long id,
            @Parameter(description = "Comma separated list of the extra data to include, for example 'lessons'")
            @RequestParam(name = "include", defaultValue = "") String include) {
        CourseDto course = courseService.getCourseById(id, includesLessons(include));
        return ok(course);
    }

    private boolean includesLessons(String include) {
        if (include == null) {
            return false;
        }
        return Arrays.stream(include.split(","))
                .map(String::trim)
                .anyMatch("lessons"::equalsIgnoreCase);
    }

    @PostMapping
    @Operation(summary = "Create a course", description = "Creates a course and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "The course was created"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<CourseDto> createCourse(@RequestBody CourseDto courseDto) {
        CourseDto createdCourse = courseService.createCourse(courseDto);
        return created(createdCourse);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a course", description = "Updates a course and returns it")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The course was updated"),
            @ApiResponse(responseCode = "400", description = "The request was rejected",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "404", description = "There is no course with that id")
    })
    public ResponseEntity<CourseDto> updateCourse(@PathVariable Long id, @RequestBody CourseDto courseDto) {
        CourseDto updatedCourse = courseService.updateCourse(id, courseDto);
        return ok(updatedCourse);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a course",
            description = "Deletes a course together with its lessons and the progress recorded for those lessons")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "The course was deleted"),
            @ApiResponse(responseCode = "401", description = "Authentication is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "403", description = "The ADMIN role is required",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class)))
    })
    public ResponseEntity<Void> deleteCourse(@PathVariable Long id) {
        courseService.deleteCourse(id);
        return noContent();
    }
}
