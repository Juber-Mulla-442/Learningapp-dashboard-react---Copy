package com.learningapp.dto;

import com.learningapp.model.QaidaExercise;

public class QaidaExerciseResponse {

    private final Long id;
    private final Long lessonId;
    private final String title;
    private final String instruction;
    private final String exerciseType;
    private final String content;
    private final String answer;
    private final Integer exerciseOrder;
    private final boolean published;

    public QaidaExerciseResponse(QaidaExercise exercise) {
        this.id = exercise.getId();
        this.lessonId = exercise.getLesson().getId();
        this.title = exercise.getTitle();
        this.instruction = exercise.getInstruction();
        this.exerciseType = exercise.getExerciseType();
        this.content = exercise.getContent();
        this.answer = exercise.getAnswer();
        this.exerciseOrder = exercise.getExerciseOrder();
        this.published = exercise.isPublished();
    }

    public Long getId() { return id; }
    public Long getLessonId() { return lessonId; }
    public String getTitle() { return title; }
    public String getInstruction() { return instruction; }
    public String getExerciseType() { return exerciseType; }
    public String getContent() { return content; }
    public String getAnswer() { return answer; }
    public Integer getExerciseOrder() { return exerciseOrder; }
    public boolean isPublished() { return published; }
}