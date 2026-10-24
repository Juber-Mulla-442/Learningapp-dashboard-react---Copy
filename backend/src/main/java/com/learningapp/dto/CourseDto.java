package com.learningapp.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * The course representation returned by the course endpoints.
 *
 * <p>{@code lessonIds} is always populated and stays the primary representation of the course
 * content, so the default response body is unchanged.
 *
 * <p>{@code lessons} is an optional enrichment that carries the full lesson objects instead of
 * only their identifiers. It is {@code null} unless a caller explicitly asks for it
 * ({@code ?include=lessons}), and because the field is excluded when {@code null} it never
 * appears in the default response. That keeps the existing API contract intact while removing
 * the need for a second request to resolve a course's lessons.
 */
public class CourseDto {
    private Long id;
    private String title;
    private String description;
    private List<Long> lessonIds;

    /**
     * The full lesson objects of this course. Excluded from the response unless they were
     * explicitly requested, so the default course response is unchanged.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<LessonDto> lessons;

    public CourseDto() {
    }

    public CourseDto(Long id, String title, String description, List<Long> lessonIds) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.lessonIds = lessonIds;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Long> getLessonIds() {
        return lessonIds;
    }

    public void setLessonIds(List<Long> lessonIds) {
        this.lessonIds = lessonIds;
    }

    /**
     * The full lesson objects of this course, or {@code null} when they were not requested.
     */
    public List<LessonDto> getLessons() {
        return lessons;
    }

    public void setLessons(List<LessonDto> lessons) {
        this.lessons = lessons;
    }
}
