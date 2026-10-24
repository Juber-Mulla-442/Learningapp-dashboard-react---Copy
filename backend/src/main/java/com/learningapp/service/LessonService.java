package com.learningapp.service;

import com.learningapp.dto.LessonDto;
import com.learningapp.model.Lesson;
import com.learningapp.model.Course;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.service.validation.RequestValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LessonService extends BaseService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final ProgressRepository progressRepository;
    private final RequestValidator requestValidator;

    public LessonService(LessonRepository lessonRepository,
                         CourseRepository courseRepository,
                         ProgressRepository progressRepository,
                         RequestValidator requestValidator) {
        this.lessonRepository = lessonRepository;
        this.courseRepository = courseRepository;
        this.progressRepository = progressRepository;
        this.requestValidator = requestValidator;
    }

    public List<LessonDto> getAllLessons() {
        return lessonRepository.findAll().stream()
                .map(LessonDto::from).collect(Collectors.toList());
    }

    /**
     * Returns the lessons of a single course. The course has to exist, so a request for an
     * unknown course reports "course not found" rather than an empty list.
     */
    public List<LessonDto> getLessonsByCourseId(Long courseId) {
        requestValidator.requireCourse(courseId);
        return lessonRepository.findAllByCourseId(courseId).stream()
                .map(LessonDto::from).collect(Collectors.toList());
    }

    public LessonDto getLessonById(Long id) {
        Lesson lesson = requireFound(lessonRepository.findById(id), "Lesson", id);
        return LessonDto.from(lesson);
    }

    public LessonDto createLesson(LessonDto lessonDto) {
        if (lessonDto.getCourseId() == null) {
            throw new IllegalArgumentException("courseId is required.");
        }
        Course course = requireFound(courseRepository.findById(lessonDto.getCourseId()), "Course", lessonDto.getCourseId());
        Lesson lesson = new Lesson();
        lesson.setTitle(lessonDto.getTitle());
        lesson.setContent(lessonDto.getContent());
        lesson.setCourse(course);
        return LessonDto.from(lessonRepository.save(lesson));
    }

    public LessonDto updateLesson(Long id, LessonDto lessonDto) {
        Lesson lesson = requireFound(lessonRepository.findById(id), "Lesson", id);
        lesson.setTitle(lessonDto.getTitle());
        lesson.setContent(lessonDto.getContent());
        if (lessonDto.getCourseId() != null) {
            Course course = requireFound(courseRepository.findById(lessonDto.getCourseId()), "Course", lessonDto.getCourseId());
            lesson.setCourse(course);
        }
        return LessonDto.from(lessonRepository.save(lesson));
    }

    /**
     * Removes a lesson.
     *
     * <p>The progress rows of the removed lesson are cleared explicitly, because the progress
     * table stores plain lesson identifiers rather than foreign keys. Leaving them behind would
     * produce progress records that point at a lesson that no longer exists.
     */
    @Transactional
    public void deleteLesson(Long id) {
        lessonRepository.findById(id).ifPresent(lesson -> {
            progressRepository.deleteAllByLessonId(lesson.getId());
            lessonRepository.delete(lesson);
        });
    }
}
