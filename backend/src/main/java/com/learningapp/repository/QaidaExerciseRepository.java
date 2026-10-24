package com.learningapp.repository;

import com.learningapp.model.QaidaExercise;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QaidaExerciseRepository extends JpaRepository<QaidaExercise, Long> {

    List<QaidaExercise> findAllByLesson_IdAndPublishedTrueOrderByExerciseOrderAsc(Long lessonId);

    List<QaidaExercise> findAllByLesson_IdOrderByExerciseOrderAsc(Long lessonId);

    Optional<QaidaExercise> findByIdAndPublishedTrue(Long id);

    boolean existsByLesson_IdAndExerciseOrder(Long lessonId, Integer exerciseOrder);

    boolean existsByLesson_IdAndExerciseOrderAndIdNot(
            Long lessonId,
            Integer exerciseOrder,
            Long id
    );
}