package com.learningapp.dto;

import com.learningapp.model.QaidaSection;

public class QaidaSectionResponse {
    private final Long id;
    private final String title;
    private final String description;
    private final Integer order;

    public QaidaSectionResponse(QaidaSection section) {
        this.id = section.getId();
        this.title = section.getTitle();
        this.description = section.getDescription();
        this.order = section.getDisplayOrder();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Integer getOrder() { return order; }
}