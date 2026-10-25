package com.learningapp.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class QaidaLessonRequest {
    @NotNull
    private Long sectionId;

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotBlank
    @Size(max = 1000)
    private String description;

    // Accepts the legacy Admin payload; the lesson service no longer persists it.
    private String content;

    private String letters;

    @NotNull
    @Min(1)
    private Integer order;

    private boolean published;

    public Long getSectionId() { return sectionId; }
    public void setSectionId(Long sectionId) { this.sectionId = sectionId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getLetters() { return letters; }
    public void setLetters(String letters) { this.letters = letters; }
    public Integer getOrder() { return order; }
    public void setOrder(Integer order) { this.order = order; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
}