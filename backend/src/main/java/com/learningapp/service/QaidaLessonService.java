package com.learningapp.service;

import com.learningapp.dto.QaidaLessonRequest;
import com.learningapp.dto.QaidaLessonResponse;
import com.learningapp.model.QaidaLesson;
import com.learningapp.model.QaidaSection;
import com.learningapp.repository.QaidaLessonRepository;
import com.learningapp.service.validation.RequestValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class QaidaLessonService extends BaseService {
    private final QaidaLessonRepository lessonRepository;
    private final QaidaSectionService sectionService;
    private final RequestValidator requestValidator;

    public QaidaLessonService(QaidaLessonRepository lessonRepository, QaidaSectionService sectionService,
                              RequestValidator requestValidator) {
        this.lessonRepository = lessonRepository;
        this.sectionService = sectionService;
        this.requestValidator = requestValidator;
    }

    @Transactional(readOnly = true)
    public List<QaidaLessonResponse> getPublishedLessons(Long sectionId) {
        sectionService.findSection(sectionId);
        return lessonRepository.findAllBySection_IdAndPublishedTrueOrderByDisplayOrderAsc(sectionId).stream()
                .map(QaidaLessonResponse::new).toList();
    }

    @Transactional(readOnly = true)
    public QaidaLessonResponse getPublishedLesson(Long id) {
        QaidaLesson lesson = requireFound(lessonRepository.findByIdAndPublishedTrue(id), "Published Qaida lesson", id);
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
        requestValidator.requireFreeQaidaLessonOrder(section.getId(), request.getOrder(), null);
        requestValidator.requirePublishableContent(request);

        QaidaLesson lesson = new QaidaLesson();
        lesson.setSection(section);
        apply(lesson, request);
        return new QaidaLessonResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public QaidaLessonResponse updateLesson(Long id, QaidaLessonRequest request) {
        QaidaLesson lesson = requireFound(lessonRepository.findById(id), "Qaida lesson", id);
        QaidaSection section = sectionService.findSection(request.getSectionId());
        requestValidator.requireFreeQaidaLessonOrder(section.getId(), request.getOrder(), id);
        requestValidator.requirePublishableContent(request);

        lesson.setSection(section);
        apply(lesson, request);
        return new QaidaLessonResponse(lessonRepository.save(lesson));
    }

    @Transactional
    public void deleteLesson(Long id) {
        QaidaLesson lesson = requireFound(lessonRepository.findById(id), "Qaida lesson", id);
        lessonRepository.delete(lesson);
    }

    private void apply(QaidaLesson lesson, QaidaLessonRequest request) {
        lesson.setTitle(request.getTitle().trim());
        lesson.setDescription(request.getDescription().trim());
        lesson.setContent(request.getContent());
        if (request.getLetters() != null) {
            lesson.setLetters(request.getLetters());
        }
        lesson.setDisplayOrder(request.getOrder());
        lesson.setPublished(request.isPublished());
    }
}
