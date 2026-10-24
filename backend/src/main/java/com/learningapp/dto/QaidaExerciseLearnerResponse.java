package com.learningapp.dto;

import com.learningapp.model.QaidaExercise;

public class QaidaExerciseLearnerResponse {

    private final Long id;
    private final String title;
    private final String instruction;
    private final String exerciseType;
    private final String content;
    private final Integer exerciseOrder;

    public QaidaExerciseLearnerResponse(QaidaExercise exercise) {
        this.id = exercise.getId();
        this.title = exercise.getTitle();
        this.instruction = exercise.getInstruction();
        this.exerciseType = exercise.getExerciseType();
        this.content = exercise.getContent();
        this.exerciseOrder = exercise.getExerciseOrder();
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getInstruction() { return instruction; }
    public String getExerciseType() { return exerciseType; }
    public String getContent() { return content; }
    public Integer getExerciseOrder() { return exerciseOrder; }
}
