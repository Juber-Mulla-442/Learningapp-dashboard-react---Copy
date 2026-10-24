package com.learningapp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.QaidaLesson;
import com.learningapp.model.QaidaSection;
import com.learningapp.repository.QaidaLessonRepository;
import com.learningapp.repository.QaidaSectionRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Component
@Order(2)
public class QaidaLessonSeeder implements ApplicationRunner {
    private final QaidaLessonRepository lessonRepository;
    private final QaidaSectionRepository sectionRepository;
    private final ObjectMapper objectMapper;

    public QaidaLessonSeeder(QaidaLessonRepository lessonRepository, QaidaSectionRepository sectionRepository,
                             ObjectMapper objectMapper) {
        this.lessonRepository = lessonRepository;
        this.sectionRepository = sectionRepository;
        this.objectMapper = objectMapper;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws Exception {
        seedAlphabetLesson();
        seedJointLettersLesson();
    }

    private void seedAlphabetLesson() throws Exception {
        QaidaSection section = findAlphabetSection();
        if (lessonRepository.existsBySection_IdAndDisplayOrder(section.getId(), 1)) return;

        String lessonOneContent = objectMapper.writeValueAsString(Map.of(
                "introduction", "The Arabic alphabet, called al-huruf al-abjad, consists of 28 letters.",
                "instructions", "Practice each letter slowly. Identify the letter and its dot position, then read from right to left. Repeat each letter several times until you feel comfortable."
        ));

        String lettersJson = objectMapper.writeValueAsString(List.of(
                Map.of("letter", "ا", "name", "Alif", "transliteration", "A"),
                Map.of("letter", "ب", "name", "Ba", "transliteration", "B"),
                Map.of("letter", "ت", "name", "Ta", "transliteration", "T"),
                Map.of("letter", "ث", "name", "Thay", "transliteration", "Th"),
                Map.of("letter", "ج", "name", "Jim", "transliteration", "J"),
                Map.of("letter", "ح", "name", "Hha", "transliteration", "Hh"),
                Map.of("letter", "خ", "name", "Kha", "transliteration", "Kh"),
                Map.of("letter", "د", "name", "Dal", "transliteration", "D"),
                Map.of("letter", "ذ", "name", "Dhad", "transliteration", "DH"),
                Map.of("letter", "ر", "name", "Ra", "transliteration", "R"),
                Map.of("letter", "ز", "name", "Zay", "transliteration", "Z"),
                Map.of("letter", "س", "name", "Saad", "transliteration", "S"),
                Map.of("letter", "ش", "name", "Shin", "transliteration", "Sh"),
                Map.of("letter", "ص", "name", "Saad Saghir", "transliteration", "SS"),
                Map.of("letter", "ض", "name", "Dhad Saghir", "transliteration", "Dh"),
                Map.of("letter", "ط", "name", "Taah", "transliteration", "T"),
                Map.of("letter", "ظ", "name", "Zah", "transliteration", "Z"),
                Map.of("letter", "ع", "name", "Ayn", "transliteration", ""),
                Map.of("letter", "غ", "name", "Ghayn", "transliteration", "GH"),
                Map.of("letter", "ف", "name", "Feh", "transliteration", "F"),
                Map.of("letter", "ق", "name", "Qaf", "transliteration", "Q"),
                Map.of("letter", "ك", "name", "Kaf", "transliteration", "K"),
                Map.of("letter", "ل", "name", "Lam", "transliteration", "L"),
                Map.of("letter", "م", "name", "Meem", "transliteration", "M"),
                Map.of("letter", "ن", "name", "Noon", "transliteration", "N"),
                Map.of("letter", "ه", "name", "Hha", "transliteration", "H"),
                Map.of("letter", "و", "name", "Waw", "transliteration", "W"),
                Map.of("letter", "ي", "name", "Yaa", "transliteration", "Y")
        ));

        QaidaLesson lesson = new QaidaLesson();
        lesson.setSection(section);
        lesson.setTitle("The Alphabets");
        lesson.setDescription("Meet the Arabic letters and their forms.");
        lesson.setContent(lessonOneContent);
        lesson.setLetters(lettersJson);
        lesson.setDisplayOrder(1);
        lesson.setPublished(true);
        lessonRepository.save(lesson);
    }

    private void seedJointLettersLesson() throws Exception {
        QaidaSection section = sectionRepository.findAllByOrderByDisplayOrderAsc().stream()
                .filter(item -> Integer.valueOf(2).equals(item.getDisplayOrder()))
                .filter(item -> "Joint Letters".equalsIgnoreCase(item.getTitle()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "Qaida section 2 (Joint Letters) must exist before its lesson can be seeded."));
                     if (lessonRepository.existsBySection_IdAndDisplayOrder(section.getId(), 1)) {
        return;
    }


        QaidaLesson lesson = lessonRepository.findAllBySection_IdOrderByDisplayOrderAsc(section.getId()).stream()
                .filter(item -> Integer.valueOf(1).equals(item.getDisplayOrder()))
                .findFirst()
                .orElseGet(QaidaLesson::new);

        lesson.setSection(section);
        lesson.setTitle("Joint Letters");
        lesson.setDescription("Learn how Arabic letters join together to form connected letter combinations.");
        lesson.setContent(objectMapper.writeValueAsString(Map.of(
                "introduction", "In this lesson we will learn how words are formed by joining alphabets. Have your students identify every alphabet in a word, e.g. (ب) is actually (ب + ا). We will also learn the different shapes of particular letters, e.g. (ي).",
                "letters", List.of(
                        Map.of("letter", "لا"),
                        Map.of("letter", "با"),
                        Map.of("letter", "را"),
                        Map.of("letter", "لا"),
                        Map.of("letter", "ا"),
                        Map.of("letter", "لب"),
                        Map.of("letter", "لا"),
                        Map.of("letter", "ح"),
                        Map.of("letter", "لا"),
                        Map.of("letter", "ل"),
                        Map.of("letter", "ي"),
                        Map.of("letter", "ب"),
                        Map.of("letter", "ب"),
                        Map.of("letter", "ك"),
                        Map.of("letter", "ك"),
                        Map.of("letter", "ت"),
                        Map.of("letter", "ب"),
                        Map.of("letter", "ث"),
                        Map.of("letter", "كت"),
                        Map.of("letter", "كا"),
                        Map.of("letter", "ن"),
                        Map.of("letter", "ب"),
                        Map.of("letter", "ي"),
                        Map.of("letter", "ن"),
                        Map.of("letter", "ث"),
                        Map.of("letter", "يس"),
                        Map.of("letter", "بس"),
                        Map.of("letter", "ثا"),
                        Map.of("letter", "يا"),
                        Map.of("letter", "تا"),
                        Map.of("letter", "ثے"),
                        Map.of("letter", "جھ"),
                        Map.of("letter", "ش"),
                        Map.of("letter", "ش"),
                        Map.of("letter", "س")
                )
        )));
        lesson.setDisplayOrder(1);
        lesson.setPublished(true);
        lessonRepository.save(lesson);
    }

    private QaidaSection findAlphabetSection() {
        return sectionRepository.findAllByOrderByDisplayOrderAsc().stream()
                .filter(section -> Integer.valueOf(1).equals(section.getDisplayOrder()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Qaida section 1 must be seeded before Qaida lessons."));
    }
}
