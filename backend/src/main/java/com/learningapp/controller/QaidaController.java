package com.learningapp.controller;

import com.learningapp.dto.QaidaLessonResponse;
import com.learningapp.dto.QaidaSectionResponse;
import com.learningapp.service.QaidaLessonService;
import com.learningapp.service.QaidaSectionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/qaida")
public class QaidaController {
    private final QaidaSectionService sectionService;
    private final QaidaLessonService lessonService;

    public QaidaController(QaidaSectionService sectionService, QaidaLessonService lessonService) {
        this.sectionService = sectionService;
        this.lessonService = lessonService;
    }

    @GetMapping("/sections")
    public ResponseEntity<List<QaidaSectionResponse>> getSections() {
        return ResponseEntity.ok(sectionService.getSections());
    }

    @GetMapping("/sections/{id}")
    public ResponseEntity<QaidaSectionResponse> getSection(@PathVariable Long id) {
        return ResponseEntity.ok(sectionService.getSection(id));
    }

    @GetMapping("/sections/{id}/lessons")
    public ResponseEntity<List<QaidaLessonResponse>> getPublishedLessons(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getPublishedLessons(id));
    }

    @GetMapping("/lessons/{id}")
    public ResponseEntity<QaidaLessonResponse> getPublishedLesson(@PathVariable Long id) {
        return ResponseEntity.ok(lessonService.getPublishedLesson(id));
    }
}