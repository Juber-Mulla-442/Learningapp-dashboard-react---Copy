package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Course;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.repository.UserRepository;
import com.learningapp.service.validation.RequestValidator;
import com.learningapp.service.validation.ValidationUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Phase 3 - Backend Reliability.
 *
 * <p>Covers the four items of the fix plan:
 * <ol>
 *   <li>Validation separation: the checks the services share live in the validation classes and
 *       the services no longer repeat them.</li>
 *   <li>Base service and controller classes: the shared behaviour is in one place and the
 *       endpoints answer with the same statuses they answered with before.</li>
 *   <li>Error handling: a failure still carries the body shape it had, and now also names the
 *       field that was rejected.</li>
 *   <li>API documentation: the OpenAPI contract is generated and describes every endpoint.</li>
 * </ol>
 */
@SpringBootTest
@AutoConfigureMockMvc
class BackendReliabilityTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private LessonRepository lessonRepository;
    @Autowired private ProgressRepository progressRepository;
    @Autowired private PasswordEncoder passwordEncoder;
    @Autowired private RequestValidator requestValidator;

    @BeforeEach
    void clearData() {
        progressRepository.deleteAll();
        lessonRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ---------------------------------------------------------------- validation separation

    @Test
    void validationUtilsTrimsAndFallsBack() {
        assertEquals("value", ValidationUtils.trimToDefault("  value  ", "fallback"));
        assertEquals("fallback", ValidationUtils.trimToDefault("   ", "fallback"));
        assertEquals("fallback", ValidationUtils.trimToDefault(null, "fallback"));
    }

    @Test
    void validationUtilsReportsTheExpectedMessage() {
        IllegalArgumentException missing = assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireNonNull(null, "A valid role is required."));
        assertEquals("A valid role is required.", missing.getMessage());

        IllegalArgumentException blank = assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireNonBlank("   ", "A reset token is required."));
        assertEquals("A reset token is required.", blank.getMessage());
    }

    @Test
    void validationUtilsRejectsMismatchedPasswords() {
        IllegalArgumentException mismatch = assertThrows(IllegalArgumentException.class,
                () -> ValidationUtils.requireMatchingPasswords("secret-one", "secret-two"));
        assertEquals("Passwords do not match.", mismatch.getMessage());
    }

    @Test
    void theRequestValidatorReportsAMissingCourseAsNotFound() {
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class,
                () -> requestValidator.requireCourse(999999L));
        assertEquals("Course not found with id 999999", thrown.getMessage());
    }

    @Test
    void theRequestValidatorAcceptsAnExistingCourse() {
        Course course = saveCourse("Validated course");
        requestValidator.requireCourse(course.getId());
    }

    @Test
    void theRequestValidatorReportsAMissingLessonAsNotFound() {
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class,
                () -> requestValidator.requireLesson(999999L));
        assertEquals("Lesson not found with id 999999", thrown.getMessage());
    }

    @Test
    void aRejectedRegistrationStillReportsTheSameMessage() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Ada\",\"lastName\":\"Lovelace\","
                                + "\"username\":\"ada\",\"email\":\"ada@example.com\","
                                + "\"mobileNumber\":\"123\",\"password\":\"password-one\","
                                + "\"confirmPassword\":\"password-two\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Passwords do not match."));
    }

    // ---------------------------------------------------------------- base classes

    @Test
    void theBaseServiceReportsAMissingRecordWithItsId() {
        BaseServiceProbe probe = new BaseServiceProbe();
        ResourceNotFoundException thrown = assertThrows(ResourceNotFoundException.class,
                () -> probe.lookup(java.util.Optional.empty(), "Course", 42L));
        assertEquals("Course not found with id 42", thrown.getMessage());
    }

    @Test
    void theBaseControllerKeepsTheStatusCodes() {
        BaseControllerProbe probe = new BaseControllerProbe();
        assertEquals(200, probe.okBody("body").getStatusCode().value());
        assertEquals(201, probe.createdBody("body").getStatusCode().value());
        assertEquals(204, probe.emptyBody().getStatusCode().value());
    }

    @Test
    void theEndpointsStillAnswerWithTheSameStatuses() throws Exception {
        User admin = saveUser("reliability-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/courses").header("Authorization", bearer(token)))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/courses")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Status check\",\"description\":\"Created\"}"))
                .andExpect(status().isCreated());
    }

    // ---------------------------------------------------------------- error handling

    @Test
    void aMissingResourceStillAnswersWithAPlainTextBody() throws Exception {
        User admin = saveUser("notfound-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(get("/api/courses/{id}", 999999).header("Authorization", bearer(token)))
                .andExpect(status().isNotFound())
                .andExpect(content().string("Course not found with id 999999"));
    }

    @Test
    void aValidationFailureNamesTheFieldThatWasRejected() throws Exception {
        User admin = saveUser("validation-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"missing-password\",\"email\":\"missing@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.fieldErrors.password").isNotEmpty());
    }

    @Test
    void aValidationFailureKeepsTheMessageField() throws Exception {
        User admin = saveUser("message-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"missing-password\",\"email\":\"missing@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void aRejectedRequestStillCarriesOnlyTheMessage() throws Exception {
        User admin = saveUser("rejected-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(post("/api/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"No course\",\"content\":\"Text\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("courseId is required."))
                .andExpect(jsonPath("$.fieldErrors").doesNotExist());
    }

    @Test
    void anUnknownProgressStillAnswersWithNotFound() throws Exception {
        User admin = saveUser("progress-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        mockMvc.perform(put("/api/progress/{id}", 999999)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"progressPercentage\":50}"))
                .andExpect(status().isNotFound());
    }

    // ---------------------------------------------------------------- API documentation

    @Test
    void theOpenApiContractIsGenerated() throws Exception {
        User admin = saveUser("docs-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        MvcResult result = mockMvc.perform(get("/v3/api-docs").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn();

        String contract = result.getResponse().getContentAsString();
        assertTrue(contract.contains("/api/courses"), "The contract should list the course endpoints.");
        assertTrue(contract.contains("/api/lessons"), "The contract should list the lesson endpoints.");
        assertTrue(contract.contains("/api/progress"), "The contract should list the progress endpoints.");
        assertTrue(contract.contains("/api/auth/login"), "The contract should list the sign in endpoint.");
        assertTrue(contract.contains("/api/users"), "The contract should list the user endpoints.");
        assertTrue(contract.contains("/api/qaida"), "The contract should list the Qaida endpoints.");
        assertTrue(contract.contains("bearerAuth"), "The contract should describe the bearer token.");
    }

    @Test
    void theOpenApiContractCarriesTheConfiguredTitle() throws Exception {
        User admin = saveUser("docs-title-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        MvcResult result = mockMvc.perform(get("/v3/api-docs").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn();

        String contract = result.getResponse().getContentAsString();
        assertTrue(contract.contains("Learning App API"), "The contract should carry the configured title.");
    }

    @Test
    void theOpenApiContractIsNotOpenToEveryone() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void theOpenApiContractDescribesTheEndpointsOfEveryArea() throws Exception {
        User admin = saveUser("docs-areas-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());

        MvcResult result = mockMvc.perform(get("/v3/api-docs").header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andReturn();

        String contract = result.getResponse().getContentAsString();
        assertTrue(contract.contains("Courses"), "The contract should describe the course endpoints.");
        assertTrue(contract.contains("Lessons"), "The contract should describe the lesson endpoints.");
        assertTrue(contract.contains("Progress"), "The contract should describe the progress endpoints.");
        assertTrue(contract.contains("Authentication"), "The contract should describe the sign in endpoints.");
        assertTrue(contract.contains("Users"), "The contract should describe the user endpoints.");
        assertTrue(contract.contains("Qaida"), "The contract should describe the Qaida endpoints.");
    }

    // ---------------------------------------------------------------- helpers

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

    /**
     * Exposes the protected helper of the base service so its wording can be checked.
     */
    private static class BaseServiceProbe extends com.learningapp.service.BaseService {
        <T> T lookup(Optional<T> result, String resourceName, Long id) {
            return requireFound(result, resourceName, id);
        }
    }

    /**
     * Exposes the protected helpers of the base controller so their statuses can be checked.
     */
    private static class BaseControllerProbe extends com.learningapp.controller.BaseController {
        ResponseEntity<String> okBody(String body) {
            return ok(body);
        }

        ResponseEntity<String> createdBody(String body) {
            return created(body);
        }

        ResponseEntity<Void> emptyBody() {
            return noContent();
        }
    }
}
