package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.QaidaLesson;
import com.learningapp.repository.QaidaLessonRepository;
import com.learningapp.service.QaidaLessonLegacyLettersMigration;
import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class QaidaLessonLegacyLettersMigrationTests {
    @Test
    void migratesLegacyLettersWithoutOverwritingExistingLetters() {
        QaidaLesson legacyLesson = lesson(1L,
                "{\"introduction\":\"Learn letters\",\"letters\":[{\"letter\":\"لا\"},{\"letter\":\"با\"}]}",
                null);
        QaidaLesson legacyArrayLesson = lesson(5L, "[{\"letter\":\"را\"}]", null);
        QaidaLesson manuallyEditedLesson = lesson(2L,
                "{\"letters\":[{\"letter\":\"old value\"}]}",
                "[{\"letter\":\"manual value\"}]");
        QaidaLesson withoutLegacyLetters = lesson(3L, "{\"introduction\":\"Only text\"}", null);

        QaidaLessonRepository repository = mock(QaidaLessonRepository.class);
        when(repository.findAll()).thenReturn(List.of(
                legacyLesson, legacyArrayLesson, manuallyEditedLesson, withoutLegacyLetters));
        when(repository.updateLettersIfMissing(1L, "[{\"letter\":\"لا\"},{\"letter\":\"با\"}]"))
                .thenAnswer(invocation -> {
                    legacyLesson.setLetters(invocation.getArgument(1));
                    return 1;
                });
        when(repository.updateLettersIfMissing(5L, "[{\"letter\":\"را\"}]"))
                .thenAnswer(invocation -> {
                    legacyArrayLesson.setLetters(invocation.getArgument(1));
                    return 1;
                });

        QaidaLessonLegacyLettersMigration migration =
                new QaidaLessonLegacyLettersMigration(repository, new ObjectMapper());
        migration.run(new DefaultApplicationArguments(new String[0]));
        migration.run(new DefaultApplicationArguments(new String[0]));

        assertEquals("[{\"letter\":\"لا\"},{\"letter\":\"با\"}]", legacyLesson.getLetters());
        assertEquals("[{\"letter\":\"را\"}]", legacyArrayLesson.getLetters());
        assertEquals("[{\"letter\":\"manual value\"}]", manuallyEditedLesson.getLetters());
        assertEquals(null, withoutLegacyLetters.getLetters());
        assertEquals(
                "{\"introduction\":\"Learn letters\",\"letters\":[{\"letter\":\"لا\"},{\"letter\":\"با\"}]}",
                legacyLesson.getContent());
        verify(repository).updateLettersIfMissing(1L, "[{\"letter\":\"لا\"},{\"letter\":\"با\"}]");
        verify(repository).updateLettersIfMissing(5L, "[{\"letter\":\"را\"}]");
        verify(repository, never()).updateLettersIfMissing(2L, "[{\"letter\":\"لا\"}]");
    }

    @Test
    void skipsInvalidLegacyContentWithoutChangingLessonData() {
        QaidaLesson invalidLesson = lesson(4L, "not-json", null);
        QaidaLessonRepository repository = mock(QaidaLessonRepository.class);
        when(repository.findAll()).thenReturn(List.of(invalidLesson));

        QaidaLessonLegacyLettersMigration migration =
                new QaidaLessonLegacyLettersMigration(repository, new ObjectMapper());

        org.junit.jupiter.api.Assertions.assertDoesNotThrow(
                () -> migration.run(new DefaultApplicationArguments(new String[0])));

        assertEquals(null, invalidLesson.getLetters());
        verify(repository, never()).updateLettersIfMissing(4L, "not-json");
    }

    private QaidaLesson lesson(Long id, String content, String letters) {
        QaidaLesson lesson = new QaidaLesson();
        lesson.setId(id);
        lesson.setContent(content);
        lesson.setLetters(letters);
        return lesson;
    }
}
