package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.dto.QaidaLessonRequest;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.QaidaLessonRepository;
import com.learningapp.repository.QaidaSectionRepository;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.validation.RequestValidator;
import com.learningapp.service.validation.ValidationUtils;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

/**
 * Phase 4 - Testing, item 1: the shared validation helpers.
 *
 * <p>These are the checks the services rely on, so each one is pinned to the exact condition it
 * enforces. The wording of the messages is part of the API contract, so it is asserted here too.
 */
@ExtendWith(MockitoExtension.class)
class ValidationUnitTests {

    // ---------------------------------------------------------------- ValidationUtils

    @Test
    void aNullValueFallsBackToTheDefault() {
        assertEquals("fallback", ValidationUtils.trimToDefault(null, "fallback"));
    }

    @Test
    void aBlankValueFallsBackToTheDefault() {
        assertEquals("fallback", ValidationUtils.trimToDefault("   ", "fallback"));
        assertEquals("fallback", ValidationUtils.trimToDefault("", "fallback"));
    }

    @Test
    void aBlankValueFallsBackToAnEmptyDefault() {
        assertEquals("", ValidationUtils.trimToDefault("   ", ""));
    }

    @Test
    void aValueIsTrimmedAndKeptWhenItCarriesContent() {
        assertEquals("value", ValidationUtils.trimToDefault("  value  ", "fallback"));
    }

    @Test
    void aNullValueIsRejected() {
        assertEquals("The value is required.",
                assertThrows(IllegalArgumentException.class,
                        () -> ValidationUtils.requireNonNull(null, "The value is required.")).getMessage());
    }

    @Test
    void aValueIsAcceptedWhenItIsNotNull() {
        ValidationUtils.requireNonNull("something", "The value is required.");
    }

    @Test
    void aBlankValueIsRejected() {
        assertEquals("The value is required.",
                assertThrows(IllegalArgumentException.class,
                        () -> ValidationUtils.requireNonBlank("  ", "The value is required.")).getMessage());
    }

    @Test
    void aNullValueIsRejectedByTheBlankCheckToo() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireNonBlank(null, "The value is required."));
    }

    @Test
    void aValueWithContentIsAcceptedByTheBlankCheck() {
        ValidationUtils.requireNonBlank("something", "The value is required.");
    }

    @Test
    void twoPasswordsThatDifferAreRejected() {
        assertEquals("Passwords do not match.",
                assertThrows(IllegalArgumentException.class,
                        () -> ValidationUtils.requireMatchingPasswords("one", "other")).getMessage());
    }

    @Test
    void twoMatchingPasswordsAreAccepted() {
        ValidationUtils.requireMatchingPasswords("same", "same");
    }

    @Test
    void twoMissingPasswordsAreAcceptedBecauseTheyAreEqual() {
        ValidationUtils.requireMatchingPasswords(null, null);
    }

    @Test
    void oneMissingPasswordIsAMismatch() {
        assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireMatchingPasswords("one", null));
    }

    // ---------------------------------------------------------------- RequestValidator

    @Mock private CourseRepository courseRepository;
    @Mock private LessonRepository lessonRepository;
    @Mock private UserRepository userRepository;
    @Mock private QaidaSectionRepository qaidaSectionRepository;
    @Mock private QaidaLessonRepository qaidaLessonRepository;

    private RequestValidator validator() {
        return new RequestValidator(courseRepository, lessonRepository, userRepository,
                qaidaSectionRepository, qaidaLessonRepository, new ObjectMapper());
    }

    @Test
    void aMissingCourseIsReportedAsNotFound() {
        when(courseRepository.existsById(1L)).thenReturn(false);

        assertEquals("Course not found with id 1",
                assertThrows(ResourceNotFoundException.class, () -> validator().requireCourse(1L)).getMessage());
    }

    @Test
    void aMissingLessonIsReportedAsNotFound() {
        when(lessonRepository.existsById(2L)).thenReturn(false);

        assertEquals("Lesson not found with id 2",
                assertThrows(ResourceNotFoundException.class, () -> validator().requireLesson(2L)).getMessage());
    }

    @Test
    void aMissingUserIsReportedAsNotFound() {
        when(userRepository.existsById(3L)).thenReturn(false);

        assertEquals("User not found with id 3",
                assertThrows(ResourceNotFoundException.class, () -> validator().requireUser(3L)).getMessage());
    }

    @Test
    void aCourseThatExistsIsAccepted() {
        when(courseRepository.existsById(1L)).thenReturn(true);

        validator().requireCourse(1L);
    }

    @Test
    void aLessonThatExistsIsAccepted() {
        when(lessonRepository.existsById(2L)).thenReturn(true);

        validator().requireLesson(2L);
    }

    @Test
    void aUserThatExistsIsAccepted() {
        when(userRepository.existsById(3L)).thenReturn(true);

        validator().requireUser(3L);
    }

    @Test
    void aQaidaSectionOrderThatIsTakenIsRefused() {
        when(qaidaSectionRepository.existsByDisplayOrder(4)).thenReturn(true);

        assertEquals("A Qaida section already uses order 4.",
                assertThrows(IllegalArgumentException.class,
                        () -> validator().requireFreeQaidaSectionOrder(4, null)).getMessage());
    }

    @Test
    void aQaidaSectionOrderThatIsTakenByAnotherSectionIsRefusedWhenOneIsUpdated() {
        when(qaidaSectionRepository.existsByDisplayOrderAndIdNot(4, 9L)).thenReturn(true);

        assertEquals("A Qaida section already uses order 4.",
                assertThrows(IllegalArgumentException.class,
                        () -> validator().requireFreeQaidaSectionOrder(4, 9L)).getMessage());
    }

    @Test
    void aQaidaSectionOrderThatIsFreeIsAccepted() {
        when(qaidaSectionRepository.existsByDisplayOrder(4)).thenReturn(false);

        validator().requireFreeQaidaSectionOrder(4, null);
    }

    @Test
    void aQaidaSectionMayKeepItsOwnOrderWhenItIsUpdated() {
        when(qaidaSectionRepository.existsByDisplayOrderAndIdNot(4, 9L)).thenReturn(false);

        validator().requireFreeQaidaSectionOrder(4, 9L);
    }

    @Test
    void aQaidaLessonOrderThatIsTakenIsRefused() {
        when(qaidaLessonRepository.existsBySection_IdAndDisplayOrder(2L, 1)).thenReturn(true);

        assertEquals("A lesson in this section already uses order 1.",
                assertThrows(IllegalArgumentException.class,
                        () -> validator().requireFreeQaidaLessonOrder(2L, 1, null)).getMessage());
    }

    @Test
    void aQaidaLessonOrderThatIsTakenByAnotherLessonIsRefusedWhenOneIsUpdated() {
        when(qaidaLessonRepository.existsBySection_IdAndDisplayOrderAndIdNot(2L, 1, 8L)).thenReturn(true);

        assertEquals("A lesson in this section already uses order 1.",
                assertThrows(IllegalArgumentException.class,
                        () -> validator().requireFreeQaidaLessonOrder(2L, 1, 8L)).getMessage());
    }

    @Test
    void aQaidaLessonOrderThatIsFreeIsAccepted() {
        when(qaidaLessonRepository.existsBySection_IdAndDisplayOrder(2L, 1)).thenReturn(false);

        validator().requireFreeQaidaLessonOrder(2L, 1, null);
    }

    @Test
    void aQaidaLessonMayKeepItsOwnOrderWhenItIsUpdated() {
        when(qaidaLessonRepository.existsBySection_IdAndDisplayOrderAndIdNot(2L, 1, 8L)).thenReturn(false);

        validator().requireFreeQaidaLessonOrder(2L, 1, 8L);
    }

    @Test
    void aPublishedLessonHasToCarryContent() {
        QaidaLessonRequest published = new QaidaLessonRequest();
        published.setPublished(true);
        published.setContent("   ");

        assertEquals("Published lessons require content.",
                assertThrows(IllegalArgumentException.class,
                        () -> validator().requirePublishableContent(published)).getMessage());
    }

    @Test
    void aPublishedLessonWithoutContentAtAllIsRefused() {
        QaidaLessonRequest published = new QaidaLessonRequest();
        published.setPublished(true);

        assertThrows(IllegalArgumentException.class,
                () -> validator().requirePublishableContent(published));
    }

    @Test
    void anUnpublishedLessonDoesNotNeedContent() {
        QaidaLessonRequest unpublished = new QaidaLessonRequest();
        unpublished.setPublished(false);

        validator().requirePublishableContent(unpublished);
    }

    @Test
    void aPublishedLessonWithContentIsAccepted() {
        QaidaLessonRequest published = new QaidaLessonRequest();
        published.setPublished(true);
        published.setContent("The content");

        validator().requirePublishableContent(published);
    }
}
