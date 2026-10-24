package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.Course;
import com.learningapp.model.Lesson;
import com.learningapp.model.Progress;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Phase 2 - Data Integrity.
 *
 * <p>Covers the three data integrity items of the fix plan:
 * <ol>
 *   <li>Progress is keyed by lesson and the table carries no redundant course column. The
 *       progress rows of a removed user, lesson or course are removed with it.</li>
 *   <li>The course DTO can carry the full lesson objects, and the default response is unchanged.</li>
 *   <li>Course and lesson relationships are validated, and the course scoped lesson listing
 *       resolves the lessons of a course.</li>
 * </ol>
 */
@SpringBootTest
@AutoConfigureMockMvc
class DataIntegrityTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private LessonRepository lessonRepository;
    @Autowired private ProgressRepository progressRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @BeforeEach
    void clearData() {
        progressRepository.deleteAll();
        lessonRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    /**
     * The progress table is keyed by lesson. The schema must not carry a redundant course
     * column, because the course of a lesson is already implied by the lesson itself.
     */
    @Test
    void progressTableIsKeyedByLessonAndCarriesNoCourseColumn() {
        Course course = saveCourse("Integrity course");
        Lesson lesson = saveLesson(course, "Integrity lesson");
        User user = saveUser("integrity-user", UserRole.USER);

        progressRepository.save(new Progress(user.getId(), lesson.getId(), 40));

        assertTrue(progressRepository.existsByUserIdAndLessonId(user.getId(), lesson.getId()));
        assertEquals(1, progressRepository.findAllByUserId(user.getId()).size());
        assertEquals(1, progressRepository.findAll().size());

        // No course column exists on the entity, so the table cannot drift away from the
        // lesson centric model the services and the API use.
        assertTrue(java.util.Arrays.stream(Progress.class.getDeclaredFields())
                .noneMatch(field -> "courseId".equals(field.getName())));
    }

    /**
     * Progress rows are removed together with the user they belong to, so the table cannot keep
     * pointing at a user that no longer exists.
     */
    @Test
    void deletingAUserRemovesItsProgressRows() throws Exception {
        Course course = saveCourse("User cleanup course");
        Lesson lesson = saveLesson(course, "User cleanup lesson");
        User user = saveUser("cleanup-user", UserRole.USER);
        User admin = saveUser("cleanup-admin", UserRole.ADMIN);
        progressRepository.save(new Progress(user.getId(), lesson.getId(), 60));

        String adminToken = loginToken(admin.getUsername());
        mockMvc.perform(delete("/api/users/{id}", user.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());

        assertFalse(userRepository.existsById(user.getId()));
        assertTrue(progressRepository.findAllByUserId(user.getId()).isEmpty());
        assertTrue(progressRepository.findAll().isEmpty());
    }

    /**
     * Progress rows are removed together with the lesson they point at.
     */
    @Test
    void deletingALessonRemovesItsProgressRows() throws Exception {
        Course course = saveCourse("Lesson cleanup course");
        Lesson lesson = saveLesson(course, "Lesson cleanup lesson");
        Lesson untouched = saveLesson(course, "Untouched lesson");
        User user = saveUser("lesson-cleanup-user", UserRole.USER);
        User admin = saveUser("lesson-cleanup-admin", UserRole.ADMIN);
        progressRepository.save(new Progress(user.getId(), lesson.getId(), 30));
        progressRepository.save(new Progress(user.getId(), untouched.getId(), 70));

        String adminToken = loginToken(admin.getUsername());
        mockMvc.perform(delete("/api/lessons/{id}", lesson.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());

        assertFalse(lessonRepository.existsById(lesson.getId()));
        assertTrue(progressRepository.findAllByUserId(user.getId()).stream()
                .noneMatch(progress -> progress.getLessonId().equals(lesson.getId())));
        // The progress of the lesson that was kept is untouched.
        assertEquals(1, progressRepository.findAllByUserId(user.getId()).size());
        assertEquals(70, progressRepository.findAllByUserId(user.getId()).get(0).getProgressPercentage());
    }

    /**
     * Deleting a course removes its lessons and their progress rows, because a lesson cannot
     * exist without a course.
     */
    @Test
    void deletingACourseRemovesItsLessonsAndTheirProgressRows() throws Exception {
        Course course = saveCourse("Course cleanup course");
        Course otherCourse = saveCourse("Other course");
        Lesson lesson = saveLesson(course, "Course cleanup lesson");
        Lesson otherLesson = saveLesson(otherCourse, "Other lesson");
        User user = saveUser("course-cleanup-user", UserRole.USER);
        User admin = saveUser("course-cleanup-admin", UserRole.ADMIN);
        progressRepository.save(new Progress(user.getId(), lesson.getId(), 20));
        progressRepository.save(new Progress(user.getId(), otherLesson.getId(), 90));

        String adminToken = loginToken(admin.getUsername());
        mockMvc.perform(delete("/api/courses/{id}", course.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());

        assertFalse(courseRepository.existsById(course.getId()));
        assertFalse(lessonRepository.existsById(lesson.getId()));
        assertTrue(progressRepository.findAllByUserId(user.getId()).stream()
                .noneMatch(progress -> progress.getLessonId().equals(lesson.getId())));
        // The progress of the course that was kept is untouched.
        assertEquals(1, progressRepository.findAllByUserId(user.getId()).size());
        assertEquals(90, progressRepository.findAllByUserId(user.getId()).get(0).getProgressPercentage());
    }

    /**
     * The default course response is unchanged: it carries the lesson identifiers and no lesson
     * objects. The lesson objects are only added when they are explicitly requested.
     */
    @Test
    void courseResponseIsUnchangedByDefaultAndEnrichedOnRequest() throws Exception {
        User admin = saveUser("dto-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course course = saveCourse("DTO course");
        Lesson lesson = saveLesson(course, "DTO lesson");
        lesson.setContent("Lesson body");
        lessonRepository.save(lesson);

        mockMvc.perform(get("/api/courses/{id}", course.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(course.getId()))
                .andExpect(jsonPath("$.lessonIds").isArray())
                .andExpect(jsonPath("$.lessonIds[0]").value(lesson.getId()))
                .andExpect(jsonPath("$.lessons").doesNotExist());

        mockMvc.perform(get("/api/courses/{id}", course.getId())
                        .param("include", "lessons")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonIds[0]").value(lesson.getId()))
                .andExpect(jsonPath("$.lessons").isArray())
                .andExpect(jsonPath("$.lessons[0].id").value(lesson.getId()))
                .andExpect(jsonPath("$.lessons[0].title").value("DTO lesson"))
                .andExpect(jsonPath("$.lessons[0].content").value("Lesson body"))
                .andExpect(jsonPath("$.lessons[0].courseId").value(course.getId()));
    }

    /**
     * The lesson objects can also be requested for a whole course list.
     */
    @Test
    void courseListIsEnrichedOnRequest() throws Exception {
        User admin = saveUser("dto-list-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course course = saveCourse("List course");
        Lesson lesson = saveLesson(course, "List lesson");

        mockMvc.perform(get("/api/courses").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lessonIds[0]").value(lesson.getId()))
                .andExpect(jsonPath("$[0].lessons").doesNotExist());

        mockMvc.perform(get("/api/courses")
                        .param("include", "lessons")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lessons[0].id").value(lesson.getId()));
    }

    /**
     * The lessons of a course are resolvable without a second request, and an unknown course is
     * reported as not found rather than as an empty list.
     */
    @Test
    void lessonsCanBeListedForACourse() throws Exception {
        User admin = saveUser("course-lessons-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course course = saveCourse("Lessons course");
        Course otherCourse = saveCourse("Unrelated course");
        Lesson first = saveLesson(course, "First lesson");
        Lesson second = saveLesson(course, "Second lesson");
        saveLesson(otherCourse, "Unrelated lesson");

        mockMvc.perform(get("/api/lessons/by-course/{courseId}", course.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(first.getId()))
                .andExpect(jsonPath("$[0].courseId").value(course.getId()))
                .andExpect(jsonPath("$[1].id").value(second.getId()))
                .andExpect(jsonPath("$[1].courseId").value(course.getId()));

        mockMvc.perform(get("/api/lessons/by-course/{courseId}", 999999)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    /**
     * The progress of a course is derived from the lessons the course contains, and the same
     * ownership rules as the user scoped progress listing apply.
     */
    @Test
    void progressCanBeReadPerCourseAndRespectsOwnership() throws Exception {
        User owner = saveUser("course-progress-owner", UserRole.USER);
        User other = saveUser("course-progress-other", UserRole.USER);
        Course course = saveCourse("Progress course");
        Course otherCourse = saveCourse("Other progress course");
        Lesson lesson = saveLesson(course, "Progress lesson");
        Lesson otherLesson = saveLesson(otherCourse, "Other progress lesson");
        progressRepository.save(new Progress(owner.getId(), lesson.getId(), 55));
        progressRepository.save(new Progress(owner.getId(), otherLesson.getId(), 80));

        String ownerToken = loginToken(owner.getUsername());
        String otherToken = loginToken(other.getUsername());

        mockMvc.perform(get("/api/progress/{userId}/course/{courseId}", owner.getId(), course.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lessonId").value(lesson.getId()))
                .andExpect(jsonPath("$[0].progressPercentage").value(55));

        mockMvc.perform(get("/api/progress/{userId}/course/{courseId}", owner.getId(), course.getId())
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/progress/{userId}/course/{courseId}", owner.getId(), otherCourse.getId())
                        .header("Authorization", bearer(ownerToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lessonId").value(otherLesson.getId()));
    }

    /**
     * A lesson always belongs to an existing course, and a lesson cannot be moved to a course
     * that does not exist.
     */
    @Test
    void lessonCourseRelationshipIsValidated() throws Exception {
        User admin = saveUser("relationship-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course course = saveCourse("Relationship course");

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Orphan\",\"courseId\":999999}"))
                .andExpect(status().isNotFound());

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"No course\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Valid\",\"courseId\":" + course.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseId").value(course.getId()));
    }

    /**
     * The course response keeps every field it had before, including the ones that are null.
     * The optional lesson objects are the only addition, and they are absent unless requested.
     */
    @Test
    void courseResponseKeepsItsExistingFieldsWhenTheyAreNull() throws Exception {
        User admin = saveUser("null-fields-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course course = new Course();
        course.setTitle(null);
        course.setDescription(null);
        courseRepository.save(course);

        MvcResult result = mockMvc.perform(get("/api/courses/{id}", course.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(course.getId()))
                .andExpect(jsonPath("$.title").doesNotExist())
                .andExpect(jsonPath("$.description").doesNotExist())
                .andExpect(jsonPath("$.lessonIds").isArray())
                .andExpect(jsonPath("$.lessons").doesNotExist())
                .andReturn();

        // The null title and description are still present in the body, they are simply rendered
        // as null rather than being dropped.
        String body = result.getResponse().getContentAsString();
        assertTrue(body.contains("\"title\""));
        assertTrue(body.contains("\"description\""));
        assertFalse(body.contains("\"lessons\""));
    }

    private User saveUser(String username, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword(passwordEncoder.encode("password-for-" + username));
        user.setRole(role);
        return userRepository.save(user);
    }

    private Course saveCourse(String title) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(title + " description");
        return courseRepository.save(course);
    }

    private Lesson saveLesson(Course course, String title) {
        Lesson lesson = new Lesson();
        lesson.setTitle(title);
        lesson.setContent(title + " content");
        lesson.setCourse(course);
        return lessonRepository.save(lesson);
    }

    private String loginToken(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", "password-for-" + username))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
