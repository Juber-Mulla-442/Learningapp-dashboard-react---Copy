package com.learningapp.service;

import com.learningapp.dto.CourseDto;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Course;
import com.learningapp.repository.CourseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService {

    @Autowired
    private CourseRepository courseRepository;

    public List<CourseDto> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::toDto).collect(Collectors.toList());
    }

    public CourseDto getCourseById(@NonNull Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        return toDto(course);
    }

    public CourseDto createCourse(CourseDto courseDto) {
        Course course = new Course();
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        return toDto(courseRepository.save(course));
    }

    public CourseDto updateCourse(@NonNull Long id, CourseDto courseDto) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id " + id));
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        return toDto(courseRepository.save(course));
    }

    public void deleteCourse(@NonNull Long id) {
        courseRepository.deleteById(id);
    }

    private CourseDto toDto(Course course) {
        List<Long> lessonIds = course.getLessons() == null
                ? List.of()
                : course.getLessons().stream().map(lesson -> lesson.getId()).collect(Collectors.toList());
        return new CourseDto(course.getId(), course.getTitle(), course.getDescription(), lessonIds);
    }
}