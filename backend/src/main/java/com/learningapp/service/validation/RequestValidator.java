package com.learningapp.service.validation;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.dto.QaidaLessonRequest;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.QaidaLesson;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.QaidaLessonRepository;
import com.learningapp.repository.QaidaSectionRepository;
import com.learningapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * The checks a request has to pass before the service acts on it.
 *
 * <p>These used to sit inside the service methods, between the business rules, where they were
 * hard to see and hard to reuse. Collecting them here leaves the services describing only what
 * they do, and gives one place to look for the rules a request has to satisfy.
 *
 * <p>The wording of the messages is the wording the services produced before, and the failures
 * keep the status codes they had: a missing record is a {@code 404}, a rejected request is a
 * {@code 400}.
 */
@Component
public class RequestValidator {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final UserRepository userRepository;
    private final QaidaSectionRepository qaidaSectionRepository;
    private final QaidaLessonRepository qaidaLessonRepository;
    private final ObjectMapper objectMapper;

    public RequestValidator(CourseRepository courseRepository,
                            LessonRepository lessonRepository,
                            UserRepository userRepository,
                            QaidaSectionRepository qaidaSectionRepository,
                            QaidaLessonRepository qaidaLessonRepository,
                            ObjectMapper objectMapper) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.userRepository = userRepository;
        this.qaidaSectionRepository = qaidaSectionRepository;
        this.qaidaLessonRepository = qaidaLessonRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * Requires the course to exist.
     */
    public void requireCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw ResourceNotFoundException.notFound("Course", courseId);
        }
    }

    /**
     * Requires the lesson to exist.
     */
    public void requireLesson(Long lessonId) {
        if (!lessonRepository.existsById(lessonId)) {
            throw ResourceNotFoundException.notFound("Lesson", lessonId);
        }
    }

    /**
     * Requires the user to exist.
     */
    public void requireUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw ResourceNotFoundException.notFound("User", userId);
        }
    }

    /**
     * Requires the display order to be free within the Qaida sections.
     *
     * @param order     the order the section is asking for
     * @param currentId the section being updated, or {@code null} for a new section
     */
    public void requireFreeQaidaSectionOrder(Integer order, Long currentId) {
        boolean taken = currentId == null
                ? qaidaSectionRepository.existsByDisplayOrder(order)
                : qaidaSectionRepository.existsByDisplayOrderAndIdNot(order, currentId);
        if (taken) {
            throw new IllegalArgumentException("A Qaida section already uses order " + order + ".");
        }
    }

    /**
     * Requires the display order to be free within the Qaida lessons of one section.
     *
     * @param sectionId the section the lesson belongs to
     * @param order     the order the lesson is asking for
     * @param currentId the lesson being updated, or {@code null} for a new lesson
     */
    public void requireFreeQaidaLessonOrder(Long sectionId, Integer order, Long currentId) {
        boolean taken = currentId == null
                ? qaidaLessonRepository.existsBySection_IdAndDisplayOrder(sectionId, order)
                : qaidaLessonRepository.existsBySection_IdAndDisplayOrderAndIdNot(sectionId, order, currentId);
        if (taken) {
            throw new IllegalArgumentException("A lesson in this section already uses order " + order + ".");
        }
    }

    /**
     * Requires a published lesson to carry content, because a published lesson without content
     * would be shown to learners as an empty page.
     */
    public void requirePublishableContent(QaidaLessonRequest request) {
        if (request.isPublished() && !StringUtils.hasText(request.getContent())) {
            throw new IllegalArgumentException("Published lessons require content.");
        }
        if (StringUtils.hasText(request.getLetters())) {
            try {
                objectMapper.readValue(request.getLetters(), new TypeReference<List<QaidaLesson.LetterData>>() {
                });
            } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
                throw new IllegalArgumentException("Invalid JSON format in letters field.", e);
            }
        }
    }
}
