package com.learningapp.dto;

import com.learningapp.model.QaidaLesson;

public class QaidaLessonResponse {
    private final Long id;
    private final Long sectionId;
    private final String title;
    private final String description;
    // Exposes preserved legacy values until the database column can be retired.
    private final String content;
    private final String letters;
    private final Integer order;
    private final boolean published;

    public QaidaLessonResponse(QaidaLesson lesson) {
        this.id = lesson.getId();
        this.sectionId = lesson.getSection().getId();
        this.title = lesson.getTitle();
        this.description = lesson.getDescription();
        this.content = lesson.getContent();
        this.letters = lesson.getLetters();
        this.order = lesson.getDisplayOrder();
        this.published = lesson.isPublished();
    }

    public Long getId() { return id; }
    public Long getSectionId() { return sectionId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getContent() { return content; }
    public String getLetters() { return letters; }
    public Integer getOrder() { return order; }
    public boolean isPublished() { return published; }
}