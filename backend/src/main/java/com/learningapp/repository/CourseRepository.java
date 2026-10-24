package com.learningapp.repository;

import com.learningapp.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    // Additional query methods can be defined here

    /**
     * Loads the courses together with their lessons in a single query. The lesson collection is
     * lazy, so reading it per course would otherwise trigger one extra query per course.
     * {@code distinct} keeps one row per course even when a course has several lessons.
     */
    @Query("select distinct c from Course c left join fetch c.lessons order by c.id")
    List<Course> findAllWithLessons();

    /**
     * Loads a single course together with its lessons in a single query.
     */
    @Query("select distinct c from Course c left join fetch c.lessons where c.id = :id order by c.id")
    Optional<Course> findByIdWithLessons(@Param("id") Long id);
}
