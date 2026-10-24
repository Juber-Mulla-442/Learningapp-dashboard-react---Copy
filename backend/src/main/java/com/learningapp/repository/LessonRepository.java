package com.learningapp.repository;

import com.learningapp.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, Long> {
    /**
     * The lessons belonging to a single course. Used to serve the course-scoped lesson listing and
     * to clean up the progress rows of a course that is being removed.
     */
    @Query("select l from Lesson l where l.course.id = :courseId order by l.id")
    List<Lesson> findAllByCourseId(@Param("courseId") Long courseId);
}
