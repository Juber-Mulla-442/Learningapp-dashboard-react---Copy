package com.learningapp.controller;

import com.learningapp.dto.QaidaLessonRequest;
import com.learningapp.dto.QaidaLessonResponse;
import com.learningapp.dto.QaidaSectionRequest;
import com.learningapp.dto.QaidaSectionResponse;
import com.learningapp.service.QaidaLessonService;
import com.learningapp.service.QaidaSectionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/qaida")
public class AdminQaidaController {
    private final QaidaSectionService sectionService;
    private final QaidaLessonService lessonService;

    public AdminQaidaController(QaidaSectionService sectionService, QaidaLessonService lessonService) {
        this.sectionService = sectionService;
        this.lessonService = lessonService;
    }

    @PostMapping("/sections")
    public ResponseEntity<QaidaSectionResponse> createSection(@Valid @RequestBody QaidaSectionRequest request) {
        return ResponseEntity.status(201).body(sectionService.createSection(request));
    }

    @PutMapping("/sections/{id}")
    public ResponseEntity<QaidaSectionResponse> updateSection(
            @PathVariable Long id, @Valid @RequestBody QaidaSectionRequest request) {
        return ResponseEntity.ok(sectionService.updateSection(id, request));
    }

    @DeleteMapping("/sections/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long id) {
        sectionService.deleteSection(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/lessons")
    public ResponseEntity<List<QaidaLessonResponse>> getLessonsForAdmin(@RequestParam Long sectionId) {
        return ResponseEntity.ok(lessonService.getLessonsForAdmin(sectionId));
    }

    @PostMapping("/lessons")
    public ResponseEntity<QaidaLessonResponse> createLesson(@Valid @RequestBody QaidaLessonRequest request) {
        return ResponseEntity.status(201).body(lessonService.createLesson(request));
    }

    @PutMapping("/lessons/{id}")
    public ResponseEntity<QaidaLessonResponse> updateLesson(
            @PathVariable Long id, @Valid @RequestBody QaidaLessonRequest request) {
        return ResponseEntity.ok(lessonService.updateLesson(id, request));
    }

    @DeleteMapping("/lessons/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        lessonService.deleteLesson(id);
        return ResponseEntity.noContent().build();
    }
}