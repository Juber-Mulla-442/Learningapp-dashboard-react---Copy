package com.learningapp.service;

import com.learningapp.dto.QaidaLessonRequest;
import com.learningapp.dto.QaidaLessonResponse;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.QaidaLesson;
import com.learningapp.model.QaidaSection;
import com.learningapp.repository.QaidaLessonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class QaidaLessonService {
    private final QaidaLessonRepository lessonRepository;
    private final QaidaSectionService sectionService;

    public QaidaLessonService(QaidaLessonRepository lessonRepository, QaidaSectionService sectionService) {
        this.lessonRepository = lessonRepository;
        this.sectionService = sectionService;
    }

    @Transactional(readOnly = true)
    public List<QaidaLessonResponse> getPublishedLessons(Long sectionId) {
        sectionService.findSection(sectionId);
        return lessonRepository.findAllBySection_IdAndPublishedTrueOrderByDisplayOrderAsc(sectionId).stream()
                .map(QaidaLessonResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public QaidaLessonResponse getPublishedLesson(Long id) {
        QaidaLesson lesson = lessonRepository.findByIdAndPublishedTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Published Qaida lesson not found with id " + id));
        return new QaidaLessonResponse(lesson);
    }

    @Transactional(readOnly = true)
    public List<QaidaLessonResponse> getLessonsForAdmin(Long sectionId) {
        sectionService.findSection(sectionId);
        return lessonRepository.findAllBySection_IdOrderByDisplayOrderAsc(sectionId).stream()
                .map(QaidaLessonResponse::new).toList();
    }

    @Transactional
    public QaidaLessonResponse createLesson(QaidaLessonRequest request) {
        QaidaSection section = sectionService.findSection(request.getSectionId());
        ensureOrderAvailable(section.getId(), request.getOrder(), null);
        validatePublishable(request);

        QaidaLesson lesson = new QaidaLesson();
        lesson.setSection(section);
        apply(lesson, request);
        return new QaidaLessonResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public QaidaLessonResponse updateLesson(Long id, QaidaLessonRequest request) {
        QaidaLesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Qaida lesson not found with id " + id));
        QaidaSection section = sectionService.findSection(request.getSectionId());
        ensureOrderAvailable(section.getId(), request.getOrder(), id);
        validatePublishable(request);

        lesson.setSection(section);
        apply(lesson, request);
        return new QaidaLessonResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long id) {
        QaidaLesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Qaida lesson not found with id " + id));
        lessonRepository.delete(lesson);
    }

    private void ensureOrderAvailable(Long sectionId, Integer order, Long currentId) {
        boolean exists = currentId == null
                ? lessonRepository.existsBySection_IdAndDisplayOrder(sectionId, order)
                : lessonRepository.existsBySection_IdAndDisplayOrderAndIdNot(sectionId, order, currentId);
        if (exists) {
            throw new IllegalArgumentException("A lesson in this section already uses order " + order + ".");
        }
    }

    private void validatePublishable(QaidaLessonRequest request) {
        if (request.isPublished() && !StringUtils.hasText(request.getContent())) {
            throw new IllegalArgumentException("Published lessons require content.");
        }
    }

    private void apply(QaidaLesson lesson, QaidaLessonRequest request) {
        lesson.setTitle(request.getTitle().trim());
        lesson.setDescription(request.getDescription().trim());
        lesson.setContent(request.getContent());
        lesson.setDisplayOrder(request.getOrder());
        lesson.setPublished(request.isPublished());
    }
}