package com.learningapp;

import com.fasterxml.jackson.databind.JsonNode;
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

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ApiContractTests {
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

    @Test
    void courseResponsesMatchPersistedCourseDtoContract() throws Exception {
        User admin = saveUser("course-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        MvcResult createResult = mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Foundations\",\"description\":\"Course description\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Foundations"))
                .andExpect(jsonPath("$.description").value("Course description"))
                .andExpect(jsonPath("$.lessonIds").isArray())
                .andExpect(jsonPath("$.instructor").doesNotExist())
                .andExpect(jsonPath("$.duration").doesNotExist())
                .andReturn();
        long courseId = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/courses/{id}", courseId).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(courseId))
                .andExpect(jsonPath("$.lessonIds").isArray());
        mockMvc.perform(put("/api/courses/{id}", courseId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Updated foundations\",\"description\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated foundations"))
                .andExpect(jsonPath("$.lessonIds").isArray());
    }

    @Test
    void lessonCourseAssociationIsRequiredAndCanBeReassigned() throws Exception {
        User admin = saveUser("lesson-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course firstCourse = saveCourse("First");
        Course secondCourse = saveCourse("Second");

        MvcResult lessonResult = mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Intro\",\"content\":\"Text\",\"courseId\":" + firstCourse.getId() + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.courseId").value(firstCourse.getId()))
                .andReturn();
        long createdLessonId = objectMapper.readTree(lessonResult.getResponse().getContentAsString()).get("id").asLong();
        mockMvc.perform(get("/api/courses/{id}", firstCourse.getId()).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonIds[0]").value(createdLessonId));

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Invalid course\",\"courseId\":999999}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Missing course\"}"))
                .andExpect(status().isBadRequest());

        Lesson lesson = lessonRepository.findAll().get(0);
        mockMvc.perform(get("/api/lessons/{id}", lesson.getId()).header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(firstCourse.getId()));
        mockMvc.perform(get("/api/lessons").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].courseId").value(firstCourse.getId()));

        mockMvc.perform(put("/api/lessons/{id}", lesson.getId())
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Moved\",\"courseId\":" + secondCourse.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(secondCourse.getId()));
        mockMvc.perform(put("/api/lessons/{id}", lesson.getId())
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Keep course\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courseId").value(secondCourse.getId()));
        mockMvc.perform(put("/api/lessons/{id}", lesson.getId())
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Invalid move\",\"courseId\":999999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void progressUsesRecordIdsValidatesReferencesAndEnforcesOwnership() throws Exception {
        User owner = saveUser("progress-owner", UserRole.USER);
        User other = saveUser("progress-other", UserRole.USER);
        User admin = saveUser("progress-admin", UserRole.ADMIN);
        String ownerToken = loginToken(owner.getUsername());
        String otherToken = loginToken(other.getUsername());
        String adminToken = loginToken(admin.getUsername());
        Course course = saveCourse("Progress course");
        Lesson lesson = saveLesson(course, "Progress lesson");
        Lesson earlierLesson = saveLesson(course, "Earlier progress lesson");
        progressRepository.save(new Progress(owner.getId(), earlierLesson.getId(), 10));

        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":999999,\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":25}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.userId").value(owner.getId()))
                .andExpect(jsonPath("$.lessonId").value(lesson.getId()));

        Progress ownerProgress = progressRepository.findAllByUserId(owner.getId()).stream()
                .filter(progress -> progress.getLessonId().equals(lesson.getId()))
                .findFirst().orElseThrow();
        assertNotEquals(owner.getId(), ownerProgress.getId());
        mockMvc.perform(put("/api/progress/{id}", ownerProgress.getId())
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":75}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownerProgress.getId()))
                .andExpect(jsonPath("$.progressPercentage").value(75));

        mockMvc.perform(put("/api/progress/{id}", ownerProgress.getId())
                        .header("Authorization", bearer(otherToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":50}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/progress/{id}", ownerProgress.getId())
                        .header("Authorization", bearer(otherToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/progress/{id}", ownerProgress.getId())
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":80}"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":101}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":5}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/api/progress/{id}", ownerProgress.getId())
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":-1}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":999999,\"progressPercentage\":5}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":999999,\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":5}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":5}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(ownerToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":5}"))
                .andExpect(status().isConflict());
    }

    @Test
    void adminUserCreationHashesPasswordAndNeverReturnsIt() throws Exception {
        User admin = saveUser("user-admin", UserRole.ADMIN);
        User user = saveUser("ordinary-user", UserRole.USER);
        String adminToken = loginToken(admin.getUsername());
        String userToken = loginToken(user.getUsername());
        String body = "{\"username\":\"created-user\",\"email\":\"created@example.com\",\"name\":\"Created User\",\"password\":\"created-password\",\"role\":\"ADMIN\"}";

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/users").header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/users").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"missing-password\",\"email\":\"missing@example.com\"}"))
                .andExpect(status().isBadRequest());

        MvcResult result = mockMvc.perform(post("/api/users").header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.role").doesNotExist())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        User created = userRepository.findByUsername("created-user");
        assertEquals(UserRole.USER, created.getRole());
        assertNotEquals("created-password", created.getPassword());
        assertTrue(passwordEncoder.matches("created-password", created.getPassword()));
        assertTrue(response.has("id"));
    }

    @Test
    void roleUpdatesAndDeletionCannotRemoveFinalAdmin() throws Exception {
        User admin = saveUser("only-admin", UserRole.ADMIN);
        User user = saveUser("role-user", UserRole.USER);
        String adminToken = loginToken(admin.getUsername());
        String userToken = loginToken(user.getUsername());

        mockMvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/users/{id}/role", user.getId())
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/users/{id}", admin.getId())
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/users/{id}/role", user.getId())
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ROOT\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/users/{id}/role", admin.getId())
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"USER\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(delete("/api/users/{id}", admin.getId())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isConflict());

        User secondAdmin = saveUser("second-admin", UserRole.ADMIN);
        String secondAdminToken = loginToken(secondAdmin.getUsername());
        mockMvc.perform(patch("/api/users/{id}/role", admin.getId())
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"USER\"}"))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/users/{id}", secondAdmin.getId())
                        .header("Authorization", bearer(secondAdminToken)))
                .andExpect(status().isConflict());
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
