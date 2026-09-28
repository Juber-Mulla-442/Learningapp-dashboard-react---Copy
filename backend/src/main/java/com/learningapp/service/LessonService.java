package com.learningapp.service;

import com.learningapp.dto.LessonDto;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Lesson;
import com.learningapp.model.Course;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LessonService {

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private CourseRepository courseRepository;

    public List<LessonDto> getAllLessons() {
        return lessonRepository.findAll().stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public LessonDto getLessonById(Long id) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id " + id));
        return toDto(lesson);
    }

    public LessonDto createLesson(LessonDto lessonDto) {
        if (lessonDto.getCourseId() == null) {
            throw new IllegalArgumentException("courseId is required.");
        }
        Course course = courseRepository.findById(lessonDto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + lessonDto.getCourseId()));
        Lesson lesson = new Lesson();
        lesson.setTitle(lessonDto.getTitle());
        lesson.setContent(lessonDto.getContent());
        lesson.setCourse(course);
        return toDto(lessonRepository.save(lesson));
    }

    public LessonDto updateLesson(Long id, LessonDto lessonDto) {
        Lesson lesson = lessonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson not found with id " + id));
        lesson.setTitle(lessonDto.getTitle());
        lesson.setContent(lessonDto.getContent());
        if (lessonDto.getCourseId() != null) {
            Course course = courseRepository.findById(lessonDto.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + lessonDto.getCourseId()));
            lesson.setCourse(course);
        }
        return toDto(lessonRepository.save(lesson));
    }

    public void deleteLesson(Long id) {
        lessonRepository.deleteById(id);
    }

    private LessonDto toDto(Lesson lesson) {
        LessonDto dto = new LessonDto();
        dto.setId(lesson.getId());
        dto.setTitle(lesson.getTitle());
        dto.setContent(lesson.getContent());
        dto.setCourseId(lesson.getCourseId());
        return dto;
    }
}