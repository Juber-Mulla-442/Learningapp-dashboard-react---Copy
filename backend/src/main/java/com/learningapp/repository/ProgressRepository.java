package com.learningapp.repository;

import com.learningapp.model.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {
	boolean existsByUserIdAndLessonId(Long userId, Long lessonId);
	java.util.List<Progress> findAllByUserId(Long userId);
}