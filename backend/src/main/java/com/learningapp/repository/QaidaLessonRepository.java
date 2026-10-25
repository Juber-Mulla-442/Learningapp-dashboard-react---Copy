package com.learningapp.repository;

import com.learningapp.model.QaidaLesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QaidaLessonRepository extends JpaRepository<QaidaLesson, Long> {
    List<QaidaLesson> findAllBySection_IdAndPublishedTrueOrderByDisplayOrderAsc(Long sectionId);
    List<QaidaLesson> findAllBySection_IdOrderByDisplayOrderAsc(Long sectionId);
    Optional<QaidaLesson> findByIdAndPublishedTrue(Long id);
    boolean existsBySection_IdAndDisplayOrder(Long sectionId, Integer displayOrder);
    boolean existsBySection_IdAndDisplayOrderAndIdNot(Long sectionId, Integer displayOrder, Long id);

    @Modifying
    @Query("""
            update QaidaLesson lesson
            set lesson.letters = :letters
            where lesson.id = :id
              and (lesson.letters is null or trim(lesson.letters) = '')
            """)
    int updateLettersIfMissing(@Param("id") Long id, @Param("letters") String letters);
}