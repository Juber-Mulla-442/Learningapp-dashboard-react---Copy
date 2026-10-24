package com.learningapp.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "qaida_exercises", uniqueConstraints =
        @UniqueConstraint(
                name = "uk_qaida_exercise_lesson_order",
                columnNames = {"lesson_id", "exercise_order"}))
public class QaidaExercise {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private QaidaLesson lesson;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String instruction;

    @Column(name = "exercise_type", nullable = false, length = 32)
    private String exerciseType;

    @Column(columnDefinition = "text")
    private String content;

    @Column(columnDefinition = "text")
    private String answer;

    @Column(name = "exercise_order", nullable = false)
    private Integer exerciseOrder;

    @Column(nullable = false)
    private boolean published;

    public QaidaExercise() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public QaidaLesson getLesson() { return lesson; }
    public void setLesson(QaidaLesson lesson) { this.lesson = lesson; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getInstruction() { return instruction; }
    public void setInstruction(String instruction) { this.instruction = instruction; }
    public String getExerciseType() { return exerciseType; }
    public void setExerciseType(String exerciseType) { this.exerciseType = exerciseType; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public Integer getExerciseOrder() { return exerciseOrder; }
    public void setExerciseOrder(Integer exerciseOrder) { this.exerciseOrder = exerciseOrder; }
    public boolean isPublished() { return published; }
    public void setPublished(boolean published) { this.published = published; }
}