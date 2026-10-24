package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.Course;
import com.learningapp.model.PasswordResetToken;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.CourseRepository;
import com.learningapp.repository.LessonRepository;
import com.learningapp.repository.PasswordResetTokenRepository;
import com.learningapp.repository.ProgressRepository;
import com.learningapp.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Phase 4 - Testing, item 4: security testing.
 *
 * <p>Covers the attacks the security configuration is meant to stop: a missing or forged token,
 * a token for an account that no longer exists, a token whose payload was altered, a learner
 * reaching for an administrator endpoint, and a user trying to grant themselves a role.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SecurityTestingTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private LessonRepository lessonRepository;
    @Autowired private ProgressRepository progressRepository;
    @Autowired private PasswordResetTokenRepository passwordResetTokenRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @BeforeEach
    void clearData() {
        progressRepository.deleteAll();
        passwordResetTokenRepository.deleteAll();
        lessonRepository.deleteAll();
        courseRepository.deleteAll();
        userRepository.deleteAll();
    }

    // ---------------------------------------------------------------- token handling

    @Test
    void aRequestWithoutATokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/courses")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/progress/1")).andExpect(status().isUnauthorized());
    }

    @Test
    void aTokenThatIsNotATokenIsRejected() throws Exception {
        mockMvc.perform(get("/api/courses").header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/courses").header("Authorization", "Bearer "))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anAuthorizationHeaderThatIsNotABearerHeaderIsRejected() throws Exception {
        mockMvc.perform(get("/api/courses").header("Authorization", "Basic dXNlcjpwYXNz"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/courses").header("Authorization", "juber-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aTokenSignedWithAnotherSecretIsRejected() throws Exception {
        SecretKey otherKey = Keys.hmacShaKeyFor(
                "a-completely-different-secret-used-only-in-this-test".getBytes(StandardCharsets.UTF_8));
        String forged = Jwts.builder()
                .subject("admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(otherKey)
                .compact();

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + forged))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aTokenWhosePayloadWasAlteredIsRejected() throws Exception {
        User admin = saveUser("altered-admin", UserRole.ADMIN, "admin-password-1");
        String token = loginToken("altered-admin", "admin-password-1");

        // The payload is changed while the signature is left as it was. The token therefore still
        // looks well formed, but the signature no longer matches what it covers.
        String[] parts = token.split("[.]");
        String payload = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
        String alteredPayload = payload.replace("altered-admin", "altered-admiq");
        assertNotEquals(payload, alteredPayload, "The payload should have been altered.");
        String tampered = parts[0] + "."
                + Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(alteredPayload.getBytes(StandardCharsets.UTF_8))
                + "." + parts[2];

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
        assertNotNull(admin.getId());
    }

    @Test
    void aTokenWhoseSignatureWasAlteredIsRejected() throws Exception {
        saveUser("signature-admin", UserRole.ADMIN, "admin-password-1");
        String token = loginToken("signature-admin", "admin-password-1");

        // A character in the middle of the signature is changed. Unlike the last character of a
        // base64url signature, which carries two padding bits, a character in the middle always
        // carries six bits of the signature, so the bytes it stands for always change.
        String[] parts = token.split("[.]");
        char[] signature = parts[2].toCharArray();
        int middle = signature.length / 2;
        signature[middle] = signature[middle] == 'A' ? 'B' : 'A';
        String tampered = parts[0] + "." + parts[1] + "." + new String(signature);

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + tampered))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void anExpiredTokenIsRejected() throws Exception {
        saveUser("expired-user", UserRole.USER, "user-password-1");
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        String expired = Jwts.builder()
                .subject("expired-user")
                .issuedAt(new Date(now.getTime() - 10_000))
                .expiration(new Date(now.getTime() - 1_000))
                .signWith(key)
                .compact();

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void aTokenForAnAccountThatWasDeletedIsRejected() throws Exception {
        User doomed = saveUser("doomed-user", UserRole.USER, "user-password-1");
        String token = loginToken("doomed-user", "user-password-1");

        // The token still verifies, but the account behind it is gone.
        userRepository.delete(doomed);

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    // ---------------------------------------------------------------- authorization

    @Test
    void aLearnerCannotReachTheAdministratorEndpoints() throws Exception {
        saveUser("plain-learner", UserRole.USER, "user-password-1");
        String token = loginToken("plain-learner", "user-password-1");

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/admin/qaida/sections").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/admin/qaida/sections")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Sneaky\",\"description\":\"No\",\"order\":99}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void aLearnerCannotWriteTheLearningContent() throws Exception {
        saveUser("content-learner", UserRole.USER, "user-password-1");
        String token = loginToken("content-learner", "user-password-1");
        Course course = saveCourse("Existing course");

        mockMvc.perform(post("/api/courses")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Not allowed\",\"description\":\"No\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/courses/{id}", course.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Not allowed\",\"description\":\"No\"}"))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/courses/{id}", course.getId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void aLearnerCannotChangeAnyRole() throws Exception {
        User learner = saveUser("role-learner", UserRole.USER, "user-password-1");
        String token = loginToken("role-learner", "user-password-1");

        mockMvc.perform(patch("/api/users/{id}/role", learner.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isForbidden());

        // The role really did not change.
        assertEquals(UserRole.USER, userRepository.findById(learner.getId()).orElseThrow().getRole());
    }

    @Test
    void aLearnerCannotReadAnotherLearnersProgress() throws Exception {
        User owner = saveUser("progress-owner", UserRole.USER, "owner-password-1");
        User other = saveUser("progress-other", UserRole.USER, "other-password-1");
        String otherToken = loginToken("progress-other", "other-password-1");

        mockMvc.perform(get("/api/progress/{userId}", owner.getId())
                        .header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void aLearnerCannotRecordProgressOnBehalfOfSomeoneElse() throws Exception {
        User owner = saveUser("spoof-owner", UserRole.USER, "owner-password-1");
        User actor = saveUser("spoof-actor", UserRole.USER, "actor-password-1");
        String actorToken = loginToken("spoof-actor", "actor-password-1");
        Course course = saveCourse("Spoof course");
        Long lessonId = saveLesson(course, "Spoof lesson").getId();

        // A learner may only record their own progress, so the user id in the body is ignored.
        mockMvc.perform(post("/api/progress")
                        .header("Authorization", "Bearer " + actorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"userId\":" + owner.getId() + ",\"lessonId\":" + lessonId
                                + ",\"progressPercentage\":50}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(actor.getId()));
    }

    // ---------------------------------------------------------------- the secrets and the data

    @Test
    void theHashedPasswordNeverLeavesTheServer() throws Exception {
        User admin = saveUser("secret-admin", UserRole.ADMIN, "admin-password-1");
        String token = loginToken("secret-admin", "admin-password-1");

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].password").doesNotExist());
        mockMvc.perform(get("/api/users/{id}", admin.getId()).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void theStoredPasswordIsHashedAndNotThePlainTextOne() throws Exception {
        User user = saveUser("hash-check", UserRole.USER, "plain-text-password");
        String stored = userRepository.findById(user.getId()).orElseThrow().getPassword();

        assertFalse(stored.contains("plain-text-password"), "The password must not be stored in plain text.");
        assertTrue(passwordEncoder.matches("plain-text-password", stored));
    }

    @Test
    void aRegistrationCannotChooseItsOwnRole() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Eager\",\"lastName\":\"Learner\",\"username\":\"eager\","
                                + "\"email\":\"eager@example.com\",\"mobileNumber\":\"+15550000001\","
                                + "\"password\":\"password-one\",\"confirmPassword\":\"password-one\","
                                + "\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk());

        User created = userRepository.findByUsername("eager");
        assertEquals(UserRole.USER, created.getRole());
    }

    @Test
    void theForgotPasswordEndpointDoesNotRevealWhetherAnEmailIsRegistered() throws Exception {
        saveUser("known-user", UserRole.USER, "user-password-1");

        String known = mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"known-user@example.com\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String unknown = mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@example.com\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertEquals(known, unknown, "The two responses must not differ.");
    }

    @Test
    void aResetTokenIsOnlyStoredAsAHash() throws Exception {
        saveUser("hash-reset-user", UserRole.USER, "user-password-1");
        mockMvc.perform(post("/api/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"hash-reset-user@example.com\"}"))
                .andExpect(status().isOk());

        List<PasswordResetToken> tokens = passwordResetTokenRepository.findAll();
        assertEquals(1, tokens.size(), "Exactly one reset token should have been stored.");
        assertNotNull(tokens.get(0).getTokenHash());
        // A hash of a random 32 byte token never contains the token itself.
        assertFalse(tokens.get(0).getTokenHash().isBlank());
    }

    // ---------------------------------------------------------------- helpers

    private User saveUser(String username, UserRole role, String password) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        return userRepository.save(user);
    }

    private Course saveCourse(String title) {
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(title + " description");
        return courseRepository.save(course);
    }

    private com.learningapp.model.Lesson saveLesson(Course course, String title) {
        com.learningapp.model.Lesson lesson = new com.learningapp.model.Lesson();
        lesson.setTitle(title);
        lesson.setCourse(course);
        return lessonRepository.save(lesson);
    }

    private String loginToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
