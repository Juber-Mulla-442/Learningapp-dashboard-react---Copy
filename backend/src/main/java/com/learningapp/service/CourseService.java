package com.learningapp.service;

import com.learningapp.dto.CourseDto;
import com.learningapp.dto.LessonDto;
import com.learningapp.model.Course;
import com.learningapp.model.Lesson;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseService extends BaseService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final ProgressRepository progressRepository;

    public CourseService(CourseRepository courseRepository,
                         LessonRepository lessonRepository,
                         ProgressRepository progressRepository) {
        this.courseRepository = courseRepository;
        this.lessonRepository = lessonRepository;
        this.progressRepository = progressRepository;
    }

    /**
     * Returns every course. When {@code includeLessons} is set, each course also carries the full
     * lesson objects instead of only their identifiers.
     */
    public List<CourseDto> getAllCourses(boolean includeLessons) {
        return courseRepository.findAllWithLessons().stream()
                .map(course -> toDto(course, includeLessons)).collect(Collectors.toList());
    }

    /**
     * Returns a single course. When {@code includeLessons} is set, the response also carries the
     * full lesson objects instead of only their identifiers.
     */
    public CourseDto getCourseById(@NonNull Long id, boolean includeLessons) {
        Course course = requireFound(courseRepository.findByIdWithLessons(id), "Course", id);
        return toDto(course, includeLessons);
    }

    public CourseDto createCourse(CourseDto courseDto) {
        Course course = new Course();
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        return toDto(courseRepository.save(course), false);
    }

    public CourseDto updateCourse(@NonNull Long id, CourseDto courseDto) {
        Course course = requireFound(courseRepository.findById(id), "Course", id);
        course.setTitle(courseDto.getTitle());
        course.setDescription(courseDto.getDescription());
        return toDto(courseRepository.save(course), false);
    }

    /**
     * Removes a course together with its lessons.
     *
     * <p>The progress table stores plain lesson identifiers rather than foreign keys, so the
     * progress rows of the removed lessons are cleared explicitly. Leaving them behind would
     * produce progress records that point at lessons that no longer exist.
     */
    @Transactional
    public void deleteCourse(@NonNull Long id) {
        courseRepository.findById(id).ifPresent(course -> {
            List<Long> lessonIds = lessonRepository.findAllByCourseId(id).stream()
                    .map(Lesson::getId)
                    .collect(Collectors.toList());
            if (!lessonIds.isEmpty()) {
                progressRepository.deleteAllByLessonIdIn(lessonIds);
            }
            courseRepository.delete(course);
        });
    }

    /**
     * Builds the course representation.
     *
     * <p>{@code lessonIds} is always populated. The full lesson objects are only added when they
     * are explicitly requested, so the default response body is unchanged.
     */
    private CourseDto toDto(Course course, boolean includeLessons) {
        List<Lesson> lessons = course.getLessons() == null
                ? List.of()
                : course.getLessons();
        List<Long> lessonIds = lessons.stream()
                .map(Lesson::getId)
                .collect(Collectors.toList());
        CourseDto dto = new CourseDto(course.getId(), course.getTitle(), course.getDescription(), lessonIds);
        if (includeLessons) {
            dto.setLessons(lessons.stream().map(LessonDto::from).collect(Collectors.toList()));
        }
        return dto;
    }
}
