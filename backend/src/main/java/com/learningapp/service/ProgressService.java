package com.learningapp.service;

import com.learningapp.dto.ProgressDto;
import com.learningapp.dto.ProgressUpdateRequest;
import com.learningapp.exception.ConflictException;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Lesson;
import com.learningapp.model.Progress;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.service.validation.RequestValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Tracks how far a user has got through a lesson.
 *
 * <p>Progress is keyed by lesson, and both references are validated on write: the user and the
 * lesson have to exist before a progress row is created. Because the table stores plain
 * identifiers rather than foreign keys, the referential integrity of the table is maintained
 * here and in the course, lesson and user services.
 */
@Service
public class ProgressService extends BaseService {

    private final ProgressRepository progressRepository;
    private final LessonRepository lessonRepository;
    private final RequestValidator requestValidator;

    public ProgressService(ProgressRepository progressRepository,
                           LessonRepository lessonRepository,
                           RequestValidator requestValidator) {
        this.progressRepository = progressRepository;
        this.lessonRepository = lessonRepository;
        this.requestValidator = requestValidator;
    }

    @Transactional
    public ProgressDto createProgress(ProgressDto progressDto) {
        if (progressDto.getUserId() == null) {
            throw new IllegalArgumentException("userId is required for ADMIN-created progress.");
        }
        requestValidator.requireUser(progressDto.getUserId());
        requestValidator.requireLesson(progressDto.getLessonId());
        if (progressRepository.existsByUserIdAndLessonId(progressDto.getUserId(), progressDto.getLessonId())) {
            throw new ConflictException("Progress already exists for this user and lesson.");
        }

        Progress progress = new Progress(
                progressDto.getUserId(), progressDto.getLessonId(), progressDto.getProgressPercentage());
        try {
            return toDto(progressRepository.saveAndFlush(progress));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Progress already exists for this user and lesson.");
        }
    }

    public List<ProgressDto> getAllProgress() {
        return progressRepository.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<ProgressDto> getProgressByUserId(Long userId) {
        return progressRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Returns the progress a user has made across a single course, derived from the lessons the
     * course contains. The lesson identifiers of the course are resolved first so the result
     * describes the course rather than the individual lessons.
     */
    public List<ProgressDto> getProgressByUserIdAndCourseId(Long userId, Long courseId) {
        List<Long> lessonIds = lessonRepository.findAllByCourseId(courseId).stream()
                .map(Lesson::getId)
                .collect(Collectors.toList());
        if (lessonIds.isEmpty()) {
            return List.of();
        }
        return progressRepository.findAllByUserId(userId).stream()
                .filter(progress -> lessonIds.contains(progress.getLessonId()))
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public ProgressDto getProgressById(Long id) {
        return progressRepository.findById(id).map(this::toDto).orElse(null);
    }

    @Transactional
    public ProgressDto updateProgress(Long id, ProgressUpdateRequest request) {
        Progress progress = requireFound(progressRepository.findById(id), "Progress", id);
        progress.setProgressPercentage(request.getProgressPercentage());
        return toDto(progressRepository.save(progress));
    }

    @Transactional
    public void deleteProgress(Long id) {
        if (!progressRepository.existsById(id)) {
            throw ResourceNotFoundException.notFound("Progress", id);
        }
        progressRepository.deleteById(id);
    }

    private ProgressDto toDto(Progress progress) {
        return new ProgressDto(progress.getId(), progress.getUserId(), progress.getLessonId(), progress.getProgressPercentage());
    }
}
