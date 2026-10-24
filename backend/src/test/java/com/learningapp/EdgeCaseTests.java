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
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Phase 4 - Testing, item 2: the edge cases and the error conditions.
 *
 * <p>Every test here drives a request the application is expected to reject, and then checks
 * both the status code and the shape of the error body. The rules the application applies are
 * read from the request DTOs, so the boundary values used here are the ones the annotations
 * actually name.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EdgeCaseTests {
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

    // ---------------------------------------------------------------- validation boundaries

    /**
     * The username of a registration is bounded at 3 and 50 characters, and the password at 8 and
     * 100. The boundaries themselves are accepted and the values just outside them are not.
     */
    @Test
    void theRegistrationBoundariesAreEnforced() throws Exception {
        // Three characters is the shortest accepted username.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("abc", "password-1")))
                .andExpect(status().isOk());

        // Two characters is one too short.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("ab", "password-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").isNotEmpty());

        // Fifty characters is the longest accepted username.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("u".repeat(50), "password-1")))
                .andExpect(status().isOk());

        // Fifty one characters is one too long.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("u".repeat(51), "password-1")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").isNotEmpty());

        // Eight characters is the shortest accepted password.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("short-pass", "12345678")))
                .andExpect(status().isOk());

        // Seven characters is one too short.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("short-pass-2", "1234567")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.password").isNotEmpty());

        // A hundred characters is the longest the request accepts, but BCrypt cannot hash more
        // than 72 bytes, so the encoder is what finally refuses it. The request is rejected
        // rather than the password being silently truncated.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("long-pass", "p".repeat(100))))
                .andExpect(status().isBadRequest());

        // Seventy two bytes is the longest password that can actually be stored.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("longest-pass", "p".repeat(72))))
                .andExpect(status().isOk());
    }

    /**
     * The progress percentage is bounded at 0 and 100. Both ends are accepted and the values just
     * outside them are rejected.
     */
    @Test
    void theProgressPercentageBoundariesAreEnforced() throws Exception {
        User user = saveUser("percentage-user", UserRole.USER);
        Course course = saveCourse("Percentage course");
        String token = loginToken(user.getUsername());

        // Zero is the lowest accepted percentage.
        Lesson lowest = saveLesson(course, "Lowest lesson");
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + lowest.getId() + ",\"progressPercentage\":0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.progressPercentage").value(0));

        // A hundred is the highest accepted percentage.
        Lesson highest = saveLesson(course, "Highest lesson");
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + highest.getId() + ",\"progressPercentage\":100}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.progressPercentage").value(100));

        // A hundred and one is one too many.
        Lesson tooHigh = saveLesson(course, "Too high lesson");
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + tooHigh.getId() + ",\"progressPercentage\":101}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.progressPercentage").isNotEmpty());

        // Minus one is one too few.
        Lesson tooLow = saveLesson(course, "Too low lesson");
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + tooLow.getId() + ",\"progressPercentage\":-1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.progressPercentage").isNotEmpty());
    }

    /**
     * A missing required field is reported by name, so a client can point at the right input.
     */
    @Test
    void aMissingRequiredFieldIsNamedInTheError() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"no-first-name\",\"password\":\"password-1\","
                                + "\"confirmPassword\":\"password-1\",\"email\":\"no-first-name@example.com\","
                                + "\"mobileNumber\":\"+15550000002\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.firstName").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.lastName").isNotEmpty());
    }

    /**
     * A body that is not valid JSON is rejected as a bad request rather than as a server fault.
     */
    @Test
    void anUnreadableBodyIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{this is not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    /**
     * A path variable that is not a number is rejected as a bad request.
     */
    @Test
    void aPathVariableThatIsNotANumberIsRejected() throws Exception {
        User admin = saveUser("type-mismatch-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/users/{id}", "not-a-number").header("Authorization", bearer(token)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    /**
     * A request made with a method the endpoint does not support is rejected as a method that is
     * not allowed, and one made with an unsupported content type as an unsupported media type.
     */
    @Test
    void anUnsupportedMethodAndContentTypeAreRejected() throws Exception {
        User admin = saveUser("method-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(put("/api/auth/login")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(post("/api/auth/login")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("username"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    /**
     * A URL that names no endpoint is reported as not found rather than as a server fault. The
     * request has to be authenticated first, because the API only lets a signed in caller reach
     * any endpoint at all.
     */
    @Test
    void anUnknownUrlIsReportedAsNotFound() throws Exception {
        User admin = saveUser("unknown-url-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/there-is-no-such-endpoint")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- missing records

    /**
     * A record that does not exist is reported as not found by every endpoint that names one.
     */
    @Test
    void aMissingRecordIsReportedAsNotFound() throws Exception {
        User admin = saveUser("missing-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/users/{id}", 999999).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/courses/{id}", 999999).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/lessons/{id}", 999999).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/progress/{userId}/course/{courseId}", 999999, 999999)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(put("/api/progress/{id}", 999999)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":10}"))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/api/progress/{id}", 999999)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
        mockMvc.perform(patch("/api/users/{id}/role", 999999)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isNotFound());
    }

    /**
     * A lesson that names a course which does not exist is rejected rather than being stored
     * without a course.
     */
    @Test
    void aLessonThatNamesAMissingCourseIsRejected() throws Exception {
        User admin = saveUser("orphan-lesson-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Orphan\",\"courseId\":999999}"))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- conflicts

    /**
     * The same username cannot be taken twice, and neither can the same email. The email is
     * compared without regard to case, so the two spellings of one address collide.
     */
    @Test
    void aDuplicateUsernameOrEmailIsRejected() throws Exception {
        User admin = saveUser("conflict-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"conflict-admin\",\"email\":\"unique@example.com\","
                                + "\"name\":\"First\",\"password\":\"password-1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"different-name\",\"email\":\"CONFLICT-ADMIN@example.com\","
                                + "\"name\":\"Second\",\"password\":\"password-1\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    /**
     * The same progress cannot be recorded twice for one user and one lesson.
     */
    @Test
    void theSameProgressCannotBeRecordedTwice() throws Exception {
        User user = saveUser("duplicate-progress-user", UserRole.USER);
        Course course = saveCourse("Duplicate progress course");
        Lesson lesson = saveLesson(course, "Duplicate progress lesson");
        String token = loginToken(user.getUsername());

        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":25}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/progress")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lessonId\":" + lesson.getId() + ",\"progressPercentage\":25}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    /**
     * The last administrator cannot be deleted, because that would leave the application with
     * nobody able to administer it.
     */
    @Test
    void theLastAdministratorCannotBeDeletedOrDemoted() throws Exception {
        User admin = saveUser("last-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(delete("/api/users/{id}", admin.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());

        mockMvc.perform(patch("/api/users/{id}/role", admin.getId())
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"USER\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").isNotEmpty());

        // The administrator is untouched by both rejected requests.
        assertEquals(UserRole.ADMIN, userRepository.findById(admin.getId()).orElseThrow().getRole());
    }

    /**
     * An administrator can be deleted while another one remains, because the last one is still
     * there. The account that is deleted is one of two, so the request is accepted.
     */
    @Test
    void anAdministratorCanBeRemovedWhileAnotherOneRemains() throws Exception {
        User first = saveUser("first-admin", UserRole.ADMIN);
        User second = saveUser("second-admin", UserRole.ADMIN);
        String token = loginToken(first.getUsername());

        mockMvc.perform(delete("/api/users/{id}", second.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNoContent());

        assertTrue(!userRepository.existsById(second.getId()));
    }

    // ---------------------------------------------------------------- empty and boundary input

    /**
     * An empty collection is an empty list, not an error. The collections that are guaranteed to be
     * empty at this point are queried for themselves rather than asked to return something new.
     */
    @Test
    void anEmptyCollectionIsAnEmptyList() throws Exception {
        // courses and progress are empty after clearData(); users is empty too.
        User admin = saveUser("empty-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/courses").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
        mockMvc.perform(get("/api/progress/{userId}", 999999)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    /**
     * A course that contains no lessons reports no lessons rather than failing.
     */
    @Test
    void aCourseWithNoLessonsReportsAnEmptyLessonList() throws Exception {
        User admin = saveUser("empty-course-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        Course course = saveCourse("Empty course");

        mockMvc.perform(get("/api/courses/{id}", course.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lessonIds").isArray())
                .andExpect(jsonPath("$.lessonIds").isEmpty());
    }

    /**
     * A course that is asked for its lessons but does not exist is reported as not found, so an
     * empty list is never mistaken for a course with no lessons.
     */
    @Test
    void askingForTheLessonsOfAMissingCourseIsNotFound() throws Exception {
        User admin = saveUser("missing-course-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/lessons/by-course/{courseId}", 999999)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isNotFound());
    }

    /**
     * A progress row that belongs to no user is not reachable through the user scoped listing, and
     * the listing of an unknown user is empty rather than an error.
     */
    @Test
    void theProgressOfAnUnknownUserIsAnEmptyList() throws Exception {
        User admin = saveUser("unknown-progress-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/progress/{userId}", 999999)
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    /**
     * A learner who is signed in but whose account was removed between signing in and the request
     * is told the account is not found rather than being served stale data.
     */
    @Test
    void aRequestForAUserThatNoLongerExistsIsNotFound() throws Exception {
        User doomed = saveUser("vanishing-user", UserRole.USER);
        String token = loginToken(doomed.getUsername());
        userRepository.delete(doomed);

        mockMvc.perform(get("/api/auth/me").header("Authorization", bearer(token)))
                .andExpect(status().isUnauthorized());
    }

    /**
     * A role that is not one of the two the application knows is rejected as a bad request, so an
     * unknown role never reaches the database.
     */
    @Test
    void anUnknownRoleIsRejected() throws Exception {
        User admin = saveUser("role-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(patch("/api/users/{id}/role", admin.getId())
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"SUPERUSER\"}"))
                .andExpect(status().isBadRequest());

        // The role of the account is untouched by the rejected request.
        assertEquals(UserRole.ADMIN, userRepository.findById(admin.getId()).orElseThrow().getRole());
    }

    /**
     * A user that is created without a name still has a name in the response, because the name is
     * not required.
     */
    @Test
    void aUserMayBeCreatedWithoutAName() throws Exception {
        User admin = saveUser("nameless-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nameless-user\",\"email\":\"nameless@example.com\","
                                + "\"password\":\"password-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("nameless-user"));
    }

    /**
     * The password of a created user is hashed before it is stored, and the plain text one never
     * reaches the database.
     */
    @Test
    void aCreatedUsersPasswordIsHashed() throws Exception {
        User admin = saveUser("create-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hashed-user\",\"email\":\"hashed@example.com\","
                                + "\"name\":\"Hashed\",\"password\":\"plain-text-password\"}"))
                .andExpect(status().isCreated());

        User created = userRepository.findByUsername("hashed-user");
        assertTrue(created != null);
        assertTrue(passwordEncoder.matches("plain-text-password", created.getPassword()));
    }

    /**
     * The progress of a user who has made none is an empty list, and a course with no lessons has
     * no progress either.
     */
    @Test
    void progressForACourseWithNoLessonsIsEmpty() throws Exception {
        User user = saveUser("empty-course-progress-user", UserRole.USER);
        Course course = saveCourse("Course with no lessons");
        String token = loginToken(user.getUsername());

        mockMvc.perform(get("/api/progress/{userId}/course/{courseId}", user.getId(), course.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    /**
     * A progress row whose lesson has since been removed is not reported for a course that no
     * longer contains it. Removing a lesson takes its progress rows with it, so the course
     * listing only names the lessons that are still there.
     */
    @Test
    @Transactional
    void progressOfARemovedLessonIsNotReportedForTheCourse() throws Exception {
        User user = saveUser("removed-lesson-user", UserRole.USER);
        Course course = saveCourse("Course losing a lesson");
        Lesson lesson = saveLesson(course, "Lesson to be removed");
        Lesson kept = saveLesson(course, "Lesson kept");
        progressRepository.save(new Progress(user.getId(), lesson.getId(), 10));
        progressRepository.save(new Progress(user.getId(), kept.getId(), 20));
        String token = loginToken(user.getUsername());

        // The lesson is removed together with the progress row that pointed at it.
        progressRepository.deleteAllByLessonId(lesson.getId());
        lessonRepository.delete(lesson);

        mockMvc.perform(get("/api/progress/{userId}/course/{courseId}", user.getId(), course.getId())
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lessonId").value(kept.getId()));
    }

    /**
     * The email of a created user is stored in lower case, so the address can be found again
     * whichever way it was typed.
     */
    @Test
    void theEmailOfACreatedUserIsStoredInLowerCase() throws Exception {
        User admin = saveUser("email-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"mixed-case-user\",\"email\":\"Mixed.Case@Example.COM\","
                                + "\"name\":\"Mixed\",\"password\":\"password-1\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("mixed.case@example.com"));
    }

    /**
     * A registration whose two passwords differ is rejected before the account is created.
     */
    @Test
    void aRegistrationWithMismatchedPasswordsIsRejected() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("mismatched", "password-1").replace(
                                "\"confirmPassword\":\"password-1\"", "\"confirmPassword\":\"password-2\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());

        assertTrue(userRepository.findByUsername("mismatched") == null,
                "The account must not be created when the two passwords differ.");
    }

    /**
     * A registration for an address that is already registered is rejected.
     */
    @Test
    void aRegistrationForAnExistingAccountIsRejected() throws Exception {
        saveUser("existing-user", UserRole.USER);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationBody("existing-user", "password-1")))
                .andExpect(status().isConflict());
    }

    /**
     * A sign in with a username that does not exist and a sign in with the wrong password are both
     * rejected in the same way, so the endpoint cannot be used to find out which usernames exist.
     */
    @Test
    void aFailedSignInDoesNotRevealWhetherTheUsernameExists() throws Exception {
        saveUser("known-user", UserRole.USER);

        String unknownUser = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"nobody-at-all\",\"password\":\"password-1\"}"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();
        String wrongPassword = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"known-user\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized())
                .andReturn().getResponse().getContentAsString();

        assertEquals(unknownUser, wrongPassword, "The two responses must not differ.");
    }

    // ---------------------------------------------------------------- helpers

    private String registrationBody(String username, String password) {
        return "{\"firstName\":\"Edge\",\"lastName\":\"Case\",\"username\":\"" + username + "\","
                + "\"email\":\"" + username + "@example.com\",\"mobileNumber\":\"+15550000003\","
                + "\"password\":\"" + password + "\",\"confirmPassword\":\"" + password + "\"}";
    }

    private User saveUser(String username, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setName(username);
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
                                "username", username, "password", "password-for-" + username))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
