package com.learningapp.dto;

import java.util.List;

public class CourseDto {
    private Long id;
    private String title;
    private String description;
    private List<Long> lessonIds;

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
}