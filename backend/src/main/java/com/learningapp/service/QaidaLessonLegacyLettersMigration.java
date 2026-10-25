package com.learningapp.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.QaidaLesson;
import com.learningapp.repository.QaidaLessonRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Order(2)
public class QaidaLessonLegacyLettersMigration implements ApplicationRunner {
    private static final Logger logger = LoggerFactory.getLogger(QaidaLessonLegacyLettersMigration.class);

    private final QaidaLessonRepository lessonRepository;
    private final ObjectMapper objectMapper;

    public QaidaLessonLegacyLettersMigration(QaidaLessonRepository lessonRepository, ObjectMapper objectMapper) {
        this.lessonRepository = lessonRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        int migratedCount = 0;
        for (QaidaLesson lesson : lessonRepository.findAll()) {
            if (lesson.getLetters() != null && !lesson.getLetters().isBlank()) {
                continue;
            }
            if (lesson.getContent() == null || lesson.getContent().isBlank()) {
                continue;
            }

            try {
                JsonNode content = objectMapper.readTree(lesson.getContent());
                JsonNode legacyLetters = content.isArray() ? content : content.path("letters");
                if (!isLetterArray(legacyLetters, lesson.getId())) {
                    continue;
                }

                migratedCount += lessonRepository.updateLettersIfMissing(lesson.getId(), legacyLetters.toString());
            } catch (JsonProcessingException exception) {
                logger.warn("Skipping invalid legacy Qaida lesson content while migrating letters for lesson {}",
                        lesson.getId(), exception);
            }
        }

        if (migratedCount > 0) {
            logger.info("Migrated legacy letters for {} Qaida lesson(s)", migratedCount);
        }
    }

    private boolean isLetterArray(JsonNode value, Long lessonId) {
        if (!value.isArray() || value.isEmpty()) {
            return false;
        }
        for (JsonNode letter : value) {
            if (!letter.isObject()
                    || !letter.hasNonNull("letter")
                    || !letter.get("letter").isTextual()
                    || letter.get("letter").asText().isBlank()) {
                logger.warn("Skipping malformed legacy Qaida letters array during migration for lesson {}", lessonId);
                return false;
            }
        }
        return true;
    }
}
