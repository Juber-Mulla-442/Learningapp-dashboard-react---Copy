package com.learningapp.repository;

import com.learningapp.model.Progress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProgressRepository extends JpaRepository<Progress, Long> {
	boolean existsByUserIdAndLessonId(Long userId, Long lessonId);
	List<Progress> findAllByUserId(Long userId);

	/**
	 * Progress rows are keyed by lesson, so removing a lesson has to take its progress rows with
	 * it. The relation is enforced in the service layer because the progress table stores plain
	 * identifiers rather than foreign keys.
	 */
	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from Progress p where p.lessonId = :lessonId")
	void deleteAllByLessonId(@Param("lessonId") Long lessonId);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from Progress p where p.lessonId in :lessonIds")
	void deleteAllByLessonIdIn(@Param("lessonIds") Collection<Long> lessonIds);

	@Modifying(flushAutomatically = true, clearAutomatically = true)
	@Query("delete from Progress p where p.userId = :userId")
	void deleteAllByUserId(@Param("userId") Long userId);
}
