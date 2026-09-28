package com.learningapp.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ProgressDto {
    private Long id;
    private Long userId;
    @NotNull
    private Long lessonId;
    @NotNull
    @Min(0)
    @Max(100)
    private Integer progressPercentage;

    public ProgressDto() {
    }

    public ProgressDto(Long id, Long userId, Long lessonId, Integer progressPercentage) {
        this.id = id;
        this.userId = userId;
        this.lessonId = lessonId;
        this.progressPercentage = progressPercentage;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getLessonId() {
        return lessonId;
    }

    public void setLessonId(Long lessonId) {
        this.lessonId = lessonId;
    }

    public Integer getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(Integer progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
}