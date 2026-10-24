package com.learningapp;

import com.learningapp.dto.ProgressDto;
import com.learningapp.dto.ProgressUpdateRequest;
import com.learningapp.exception.ConflictException;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Lesson;
import com.learningapp.model.Progress;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.service.ProgressService;
import com.learningapp.service.validation.RequestValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Phase 4 - Testing, item 1: the progress service, covered in isolation.
 *
 * <p>The guards the service applies before it writes are hard to reach through the API, because
 * the API rejects most of them first. Driving the service directly pins down the exact condition
 * each guard checks.
 */
@ExtendWith(MockitoExtension.class)
class ProgressServiceUnitTests {

    @Mock private ProgressRepository progressRepository;
    @Mock private LessonRepository lessonRepository;
    @Mock private RequestValidator requestValidator;

    @InjectMocks private ProgressService progressService;

    @Test
    void recordingProgressWithoutAUserIdIsRejected() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> progressService.createProgress(new ProgressDto(null, null, 1L, 50)));

        assertEquals("userId is required for ADMIN-created progress.", exception.getMessage());
    }

    @Test
    void recordingTheSameProgressTwiceIsRefused() {
        when(progressRepository.existsByUserIdAndLessonId(1L, 2L)).thenReturn(true);

        ConflictException exception = assertThrows(ConflictException.class,
                () -> progressService.createProgress(new ProgressDto(null, 1L, 2L, 50)));

        assertEquals("Progress already exists for this user and lesson.", exception.getMessage());
        verify(progressRepository, never()).saveAndFlush(any(Progress.class));
    }

    @Test
    void recordingProgressForAMissingUserIsRefused() {
        doThrow(new ResourceNotFoundException("User not found with id 1"))
                .when(requestValidator).requireUser(1L);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> progressService.createProgress(new ProgressDto(null, 1L, 2L, 50)));

        assertEquals("User not found with id 1", exception.getMessage());
        verify(progressRepository, never()).saveAndFlush(any(Progress.class));
    }

    @Test
    void recordingProgressForAMissingLessonIsRefused() {
        doThrow(new ResourceNotFoundException("Lesson not found with id 2"))
                .when(requestValidator).requireLesson(2L);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> progressService.createProgress(new ProgressDto(null, 1L, 2L, 50)));

        assertEquals("Lesson not found with id 2", exception.getMessage());
        verify(progressRepository, never()).saveAndFlush(any(Progress.class));
    }

    @Test
    void recordingProgressValidatesTheUserAndTheLessonBeforeWriting() {
        when(progressRepository.existsByUserIdAndLessonId(1L, 2L)).thenReturn(false);
        when(progressRepository.saveAndFlush(any(Progress.class))).thenAnswer(invocation -> {
            Progress saved = invocation.getArgument(0);
            saved.setId(9L);
            return saved;
        });

        ProgressDto created = progressService.createProgress(new ProgressDto(null, 1L, 2L, 50));

        verify(requestValidator).requireUser(1L);
        verify(requestValidator).requireLesson(2L);
        assertEquals(9L, created.getId());
        assertEquals(50, created.getProgressPercentage());
    }

    @Test
    void theProgressOfACourseWithNoLessonsIsEmpty() {
        when(lessonRepository.findAllByCourseId(1L)).thenReturn(List.of());

        assertTrue(progressService.getProgressByUserIdAndCourseId(1L, 1L).isEmpty());
    }

    @Test
    void theProgressOfACourseIsFilteredToTheLessonsOfThatCourse() {
        Lesson inCourse = new Lesson();
        inCourse.setId(10L);
        Lesson elsewhere = new Lesson();
        elsewhere.setId(11L);
        when(lessonRepository.findAllByCourseId(1L)).thenReturn(List.of(inCourse));
        when(progressRepository.findAllByUserId(1L)).thenReturn(List.of(
                new Progress(1L, 10L, 30), new Progress(1L, 11L, 70)));

        List<ProgressDto> progress = progressService.getProgressByUserIdAndCourseId(1L, 1L);

        assertEquals(1, progress.size());
        assertEquals(10L, progress.get(0).getLessonId());
    }

    @Test
    void aProgressThatDoesNotExistIsReadAsNull() {
        when(progressRepository.findById(3L)).thenReturn(Optional.empty());

        assertNull(progressService.getProgressById(3L));
    }

    @Test
    void updatingAProgressThatDoesNotExistIsReportedAsNotFound() {
        when(progressRepository.findById(3L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> progressService.updateProgress(3L, new ProgressUpdateRequest()));

        assertEquals("Progress not found with id 3", exception.getMessage());
    }

    @Test
    void updatingAProgressStoresTheNewPercentage() {
        Progress progress = new Progress(1L, 2L, 30);
        progress.setId(3L);
        when(progressRepository.findById(3L)).thenReturn(Optional.of(progress));
        when(progressRepository.save(any(Progress.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProgressUpdateRequest request = new ProgressUpdateRequest();
        request.setProgressPercentage(75);

        ProgressDto updated = progressService.updateProgress(3L, request);

        assertEquals(75, updated.getProgressPercentage());
    }

    @Test
    void deletingAProgressThatDoesNotExistIsReportedAsNotFound() {
        when(progressRepository.existsById(3L)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> progressService.deleteProgress(3L));

        assertEquals("Progress not found with id 3", exception.getMessage());
        verify(progressRepository, never()).deleteById(any());
    }

    @Test
    void deletingAProgressThatExistsRemovesIt() {
        when(progressRepository.existsById(3L)).thenReturn(true);

        progressService.deleteProgress(3L);

        verify(progressRepository).deleteById(3L);
    }

    @Test
    void everyProgressIsListed() {
        when(progressRepository.findAll()).thenReturn(List.of(new Progress(1L, 2L, 40)));

        assertEquals(1, progressService.getAllProgress().size());
    }

    @Test
    void theProgressOfOneUserIsListed() {
        when(progressRepository.findAllByUserId(1L)).thenReturn(List.of(
                new Progress(1L, 2L, 40), new Progress(1L, 3L, 60)));

        assertEquals(2, progressService.getProgressByUserId(1L).size());
    }
}
