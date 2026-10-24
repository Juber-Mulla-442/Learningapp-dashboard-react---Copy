package com.learningapp.service;

import com.learningapp.dto.QaidaExerciseRequest;
import com.learningapp.dto.QaidaExerciseLearnerResponse;
import com.learningapp.dto.QaidaExerciseResponse;
import com.learningapp.model.QaidaExercise;
import com.learningapp.model.QaidaLesson;
import com.learningapp.repository.QaidaExerciseRepository;
import com.learningapp.repository.QaidaLessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QaidaExerciseService extends BaseService {

    private final QaidaExerciseRepository exerciseRepository;
    private final QaidaLessonRepository lessonRepository;

    public QaidaExerciseService(
            QaidaExerciseRepository exerciseRepository,
            QaidaLessonRepository lessonRepository) {
        this.exerciseRepository = exerciseRepository;
        this.lessonRepository = lessonRepository;
    }

    @Transactional(readOnly = true)
    public List<QaidaExerciseLearnerResponse> getPublishedExercises(Long lessonId) {
        requireFound(lessonRepository.findById(lessonId), "Qaida lesson", lessonId);

        return exerciseRepository
                .findAllByLesson_IdAndPublishedTrueOrderByExerciseOrderAsc(lessonId)
                .stream()
                .map(QaidaExerciseLearnerResponse::new)
                .toList();
    }

    @Transactional(readOnly = true)
    public QaidaExerciseLearnerResponse getPublishedExercise(Long exerciseId) {
        QaidaExercise exercise = requireFound(
                exerciseRepository.findByIdAndPublishedTrue(exerciseId),
                "Published Qaida exercise",
                exerciseId
        );

        return new QaidaExerciseLearnerResponse(exercise);
    }

    @Transactional(readOnly = true)
    public List<QaidaExerciseResponse> getExercisesForAdmin(Long lessonId) {
        requireFound(lessonRepository.findById(lessonId), "Qaida lesson", lessonId);

        return exerciseRepository
                .findAllByLesson_IdOrderByExerciseOrderAsc(lessonId)
                .stream()
                .map(QaidaExerciseResponse::new)
                .toList();
    }

    @Transactional
    public QaidaExerciseResponse createExercise(Long lessonId, QaidaExerciseRequest request) {
        QaidaLesson lesson = requireFound(
                lessonRepository.findById(lessonId),
                "Qaida lesson",
                lessonId
        );

        requireFreeOrder(lessonId, request.getExerciseOrder(), null);

        QaidaExercise exercise = new QaidaExercise();
        exercise.setLesson(lesson);
        apply(exercise, request);

        return new QaidaExerciseResponse(exerciseRepository.save(exercise));
    }

    @Transactional
    public QaidaExerciseResponse updateExercise(Long exerciseId, QaidaExerciseRequest request) {
        QaidaExercise exercise = requireFound(
                exerciseRepository.findById(exerciseId),
                "Qaida exercise",
                exerciseId
        );

        Long lessonId = exercise.getLesson().getId();
        requireFreeOrder(lessonId, request.getExerciseOrder(), exerciseId);
        apply(exercise, request);

        return new QaidaExerciseResponse(exerciseRepository.save(exercise));
    }

    @Transactional
    public void deleteExercise(Long exerciseId) {
        QaidaExercise exercise = requireFound(
                exerciseRepository.findById(exerciseId),
                "Qaida exercise",
                exerciseId
        );

        exerciseRepository.delete(exercise);
    }

    private void requireFreeOrder(Long lessonId, Integer exerciseOrder, Long currentId) {
        boolean orderTaken = currentId == null
                ? exerciseRepository.existsByLesson_IdAndExerciseOrder(lessonId, exerciseOrder)
                : exerciseRepository.existsByLesson_IdAndExerciseOrderAndIdNot(
                        lessonId,
                        exerciseOrder,
                        currentId
                );

        if (orderTaken) {
            throw new IllegalArgumentException(
                    "An exercise in this lesson already uses order " + exerciseOrder + "."
            );
        }
    }

    private void apply(QaidaExercise exercise, QaidaExerciseRequest request) {
        exercise.setTitle(request.getTitle().trim());
        exercise.setInstruction(request.getInstruction().trim());
        exercise.setExerciseType(request.getExerciseType().trim().toUpperCase());
        exercise.setContent(request.getContent());
        exercise.setAnswer(request.getAnswer());
        exercise.setExerciseOrder(request.getExerciseOrder());
        exercise.setPublished(request.isPublished());
    }
}