package com.learningapp.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * Tracks how far a user has got through a single lesson.
 *
 * <p>Schema decision (Phase 2 - Data Integrity): progress is keyed by <em>lesson</em>. The table
 * stores {@code user_id} and {@code lesson_id} only and deliberately has no {@code course_id}
 * column, because the course a lesson belongs to is already implied by the lesson itself.
 * Keeping a second, redundant copy of the course id is what allowed the progress table to drift
 * away from the lesson-centric model that the services, the API and the unique constraint all
 * use.
 *
 * <p>Both references are plain identifiers rather than foreign keys, so referential integrity is
 * enforced in the service layer: deleting a user, a lesson or a course removes the progress rows
 * that point at it. See {@code ProgressService} and {@code db/migration/README.md} for the
 * optional database level constraints.
 */
@Entity
@Table(name = "progress", uniqueConstraints = @UniqueConstraint(
    name = "uk_progress_user_lesson",
    columnNames = {"user_id", "lesson_id"}))
public class Progress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "lesson_id", nullable = false)
    private Long lessonId;
    @Column(name = "progress_percentage", nullable = false)
    private int progressPercentage;

    // Constructors
    public Progress() {
    }

    public Progress(Long userId, Long lessonId, int progressPercentage) {
        this.userId = userId;
        this.lessonId = lessonId;
        this.progressPercentage = progressPercentage;
    }

    // Getters and Setters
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

    public int getProgressPercentage() {
        return progressPercentage;
    }

    public void setProgressPercentage(int progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
}
