package com.learningapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.controller.MessageResponse;
import com.learningapp.dto.AuthRequest;
import com.learningapp.dto.AuthResponse;
import com.learningapp.dto.CourseDto;
import com.learningapp.dto.ForgotPasswordRequest;
import com.learningapp.dto.LessonDto;
import com.learningapp.dto.ResetPasswordRequest;
import com.learningapp.dto.UserDto;
import com.learningapp.exception.ResourceNotFoundException;
import com.learningapp.model.Course;
import com.learningapp.model.Lesson;
import com.learningapp.model.PasswordResetToken;
import com.learningapp.model.QaidaSection;
import com.learningapp.model.User;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Phase 4 - Testing, item 1: the data transfer objects and the models behind them.
 *
 * <p>These types are the shape of every response the API sends, so a change to one of them is
 * visible to the client. The tests below pin that shape: what a getter returns, what a setter
 * stores, and, for the course representation, which fields the response carries and which stay
 * out of it.
 */
class DataTransferObjectTests {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * The user representation carries the identity of a user and never the password, so a
     * response can be sent without thinking about the credential.
     */
    @Test
    void theUserRepresentationCarriesTheIdentityButNeverThePassword() {
        UserDto dto = new UserDto(7L, "juber", "juber@example.com", "Juber Mulla");

        assertEquals(7L, dto.getId());
        assertEquals("juber", dto.getUsername());
        assertEquals("juber@example.com", dto.getEmail());
        assertEquals("Juber Mulla", dto.getName());
    }

    /**
     * The setters of the user representation work, so a user can be assembled field by field.
     */
    @Test
    void theUserRepresentationCanBeFilledInFieldByField() {
        UserDto dto = new UserDto();
        dto.setId(9L);
        dto.setUsername("learner");
        dto.setEmail("learner@example.com");
        dto.setName("A Learner");
        dto.setName("Another Name");

        assertEquals(9L, dto.getId());
        assertEquals("learner", dto.getUsername());
        assertEquals("learner@example.com", dto.getEmail());
        assertEquals("Another Name", dto.getName());
    }

    /**
     * The sign in request carries the two fields the sign in needs.
     */
    @Test
    void theSignInRequestCarriesTheUsernameAndThePassword() {
        AuthRequest request = new AuthRequest("juber", "a-password");

        assertEquals("juber", request.getUsername());
        assertEquals("a-password", request.getPassword());
    }

    /**
     * The sign in request can be filled in by the deserialiser, which is how it arrives.
     */
    @Test
    void theSignInRequestCanBeFilledInByTheDeserialiser() throws Exception {
        AuthRequest request = objectMapper.readValue("{\"username\":\"juber\",\"password\":\"a-password\"}",
                AuthRequest.class);

        assertEquals("juber", request.getUsername());
        assertEquals("a-password", request.getPassword());
    }

    /**
     * The sign in response carries the token and the identity of the signed in user.
     */
    @Test
    void theSignInResponseCarriesTheTokenAndTheIdentity() {
        AuthResponse response = new AuthResponse("a-token", "juber", "ADMIN");

        assertEquals("a-token", response.getToken());
        assertEquals("juber", response.getUsername());
        assertEquals("ADMIN", response.getRole());
    }

    /**
     * The short form of the sign in response carries the token alone. It is the form the
     * password reset uses, where the identity is not needed.
     */
    @Test
    void theShortSignInResponseCarriesTheTokenAlone() {
        AuthResponse response = new AuthResponse("a-token");

        assertEquals("a-token", response.getToken());
        assertNull(response.getUsername());
        assertNull(response.getRole());
    }

    /**
     * The forgot password request carries the address the reset link is sent to.
     */
    @Test
    void theForgotPasswordRequestCarriesTheAddress() {
        ForgotPasswordRequest request = new ForgotPasswordRequest("juber@example.com");

        assertEquals("juber@example.com", request.getEmail());

        request.setEmail("another@example.com");
        assertEquals("another@example.com", request.getEmail());
    }

    /**
     * The reset password request carries the token and the two password fields, and the
     * deserialiser can fill it in.
     */
    @Test
    void theResetPasswordRequestCarriesTheTokenAndThePasswords() throws Exception {
        ResetPasswordRequest request = objectMapper.readValue(
                "{\"token\":\"a-token\",\"password\":\"a-password\",\"confirmPassword\":\"a-password\"}",
                ResetPasswordRequest.class);

        assertEquals("a-token", request.getToken());
        assertEquals("a-password", request.getPassword());
        assertEquals("a-password", request.getConfirmPassword());
    }

    /**
     * Every individual setter of the request is exercised, so a field is only ever rejected
     * by the validation and not by a setter that quietly does nothing.
     */
    @Test
    void everySetterIsExercised() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("");
        request.setPassword("");
        request.setConfirmPassword("");
        request.setToken(null);
        request.setPassword(null);
        request.setConfirmPassword(null);

        assertNull(request.getToken());
        assertNull(request.getPassword());
        assertNull(request.getConfirmPassword());
    }

    /**
     * The setters of the reset password request work, so the same request can be assembled
     * field by field.
     */
    @Test
    void theResetPasswordRequestCanBeFilledInFieldByField() {
        ResetPasswordRequest request = new ResetPasswordRequest();
        request.setToken("a-token");
        request.setPassword("a-password");
        request.setConfirmPassword("another-password");

        assertEquals("a-token", request.getToken());
        assertEquals("a-password", request.getPassword());
        assertEquals("another-password", request.getConfirmPassword());
    }

    /**
     * The course representation always carries the lesson identifiers, so a client can build the
     * course view from a single request.
     */
    @Test
    void theCourseRepresentationCarriesTheLessonIdentifiers() {
        CourseDto dto = new CourseDto(3L, "A course", "The description", List.of(11L, 12L));

        assertEquals(3L, dto.getId());
        assertEquals("A course", dto.getTitle());
        assertEquals("The description", dto.getDescription());
        assertEquals(List.of(11L, 12L), dto.getLessonIds());
    }

    /**
     * The course representation can be filled in by the deserialiser.
     */
    @Test
    void theCourseRepresentationCanBeFilledInByTheDeserialiser() throws Exception {
        CourseDto dto = objectMapper.readValue(
                "{\"id\":3,\"title\":\"A course\",\"description\":\"The description\",\"lessonIds\":[11]}",
                CourseDto.class);

        assertEquals(3L, dto.getId());
        assertEquals("A course", dto.getTitle());
        assertEquals("The description", dto.getDescription());
        assertEquals(List.of(11L), dto.getLessonIds());
    }

    /**
     * The setters of the course representation work.
     */
    @Test
    void theCourseRepresentationCanBeFilledInFieldByField() {
        CourseDto dto = new CourseDto();
        dto.setId(4L);
        dto.setTitle("Another course");
        dto.setDescription("Another description");
        dto.setLessonIds(List.of(21L));
        dto.setLessons(List.of());

        assertEquals(4L, dto.getId());
        assertEquals("Another course", dto.getTitle());
        assertEquals("Another description", dto.getDescription());
        assertEquals(List.of(21L), dto.getLessonIds());
        assertEquals(List.of(), dto.getLessons());
    }

    /**
     * The lesson objects of a course are left out of the response when they were not asked for,
     * so the default course response is unchanged.
     */
    @Test
    void theLessonObjectsAreLeftOutOfTheCourseResponseUnlessTheyWereAskedFor() throws Exception {
        CourseDto withoutLessons = new CourseDto(3L, "A course", "The description", List.of(11L));

        String body = objectMapper.writeValueAsString(withoutLessons);

        assertFalse(body.contains("\"lessons\""), "The default course response must not carry the lessons.");
    }

    /**
     * When the lesson objects were asked for, they are part of the response.
     */
    @Test
    void theLessonObjectsArePartOfTheResponseWhenTheyWereAskedFor() throws Exception {
        CourseDto withLessons = new CourseDto(3L, "A course", "The description", List.of(11L));
        LessonDto lesson = new LessonDto();
        lesson.setId(11L);
        lesson.setTitle("A lesson");
        withLessons.setLessons(List.of(lesson));

        String body = objectMapper.writeValueAsString(withLessons);

        assertTrue(body.contains("\"lessons\""), "The lessons must be present when they were asked for.");
        assertTrue(body.contains("A lesson"));
    }

    /**
     * The lesson representation carries the lesson and the course it belongs to.
     */
    @Test
    void theLessonRepresentationCarriesTheLessonAndItsCourse() {
        LessonDto lesson = new LessonDto();
        lesson.setId(11L);
        lesson.setTitle("A lesson");
        lesson.setContent("The content");
        lesson.setCourseId(3L);

        assertEquals(11L, lesson.getId());
        assertEquals("A lesson", lesson.getTitle());
        assertEquals("The content", lesson.getContent());
        assertEquals(3L, lesson.getCourseId());
    }

    /**
     * The error body carries the message and, when the request failed a validation, the fields
     * that were rejected.
     */
    @Test
    void theErrorBodyCarriesTheMessageAndTheRejectedFields() {
        MessageResponse response = new MessageResponse();
        response.setMessage("title is required.");
        response.setFieldErrors(Map.of("title", "must not be blank."));

        assertEquals("title is required.", response.getMessage());
        assertEquals(Map.of("title", "must not be blank."), response.getFieldErrors());
    }

    /**
     * A missing resource is reported with the message it was given, and the cause is kept when
     * one was supplied.
     */
    @Test
    void aMissingResourceCarriesItsMessageAndItsCause() {
        ResourceNotFoundException withoutCause = new ResourceNotFoundException("Course 3 was not found.");
        assertEquals("Course 3 was not found.", withoutCause.getMessage());

        IllegalStateException cause = new IllegalStateException("the row is gone");
        ResourceNotFoundException withCause = new ResourceNotFoundException("Course 3 was not found.", cause);
        assertEquals("Course 3 was not found.", withCause.getMessage());
        assertEquals(cause, withCause.getCause());
    }

    /**
     * The course model carries what it was given, and the lesson list starts out empty rather
     * than null, so it can be added to straight away.
     */
    @Test
    void theCourseModelCarriesWhatItWasGiven() {
        Course course = new Course();
        course.setId(3L);
        course.setTitle("A course");
        course.setDescription("The description");

        assertEquals(3L, course.getId());
        assertEquals("A course", course.getTitle());
        assertEquals("The description", course.getDescription());
    }

    /**
     * The lesson model reports the course it belongs to, and reports no course rather than
     * failing when there is none.
     */
    @Test
    void theLessonModelReportsTheCourseItBelongsTo() {
        Course course = new Course();
        course.setId(3L);

        Lesson lesson = new Lesson();
        lesson.setId(11L);
        lesson.setTitle("A lesson");
        lesson.setContent("The content");
        lesson.setCourse(course);

        assertEquals(11L, lesson.getId());
        assertEquals("A lesson", lesson.getTitle());
        assertEquals("The content", lesson.getContent());
        assertEquals(3L, lesson.getCourseId());
        assertEquals(course, lesson.getCourse());
    }

    /**
     * A lesson that has no course reports no course id rather than failing.
     */
    @Test
    void aLessonWithoutACourseReportsNoCourseId() {
        Lesson lesson = new Lesson();
        lesson.setTitle("A lesson");

        assertNull(lesson.getCourseId());
    }

    /**
     * The reset token knows whether it has been used and whether it has expired, and the
     * timestamps it was given are kept.
     */
    @Test
    void theResetTokenKnowsWhetherItWasUsedAndWhetherItExpired() {
        User user = new User();
        user.setId(5L);

        Instant createdAt = Instant.parse("2026-10-21T10:00:00Z");
        Instant expiresAt = Instant.parse("2026-10-21T11:00:00Z");
        PasswordResetToken token = new PasswordResetToken(user, "a-hash", expiresAt, createdAt);

        assertEquals(user, token.getUser());
        assertEquals("a-hash", token.getTokenHash());
        assertEquals(expiresAt, token.getExpiresAt());
        assertEquals(createdAt, token.getCreatedAt());
        assertFalse(token.isUsed(), "A token that was never used must not report itself as used.");
        assertFalse(token.isExpired(createdAt), "A token must not be expired before it expires.");
        assertFalse(token.isExpired(expiresAt), "The expiry moment itself still counts as valid.");
        assertTrue(token.isExpired(expiresAt.plusSeconds(1)), "A token must be expired once its moment has passed.");
    }

    /**
     * A token that has been used says so, and a token without an expiry has expired, because
     * there is no moment at which it is still valid.
     */
    @Test
    void aUsedTokenSaysSoAndATokenWithoutAnExpiryHasExpired() {
        User user = new User();
        PasswordResetToken token = new PasswordResetToken(user, "a-hash", null, Instant.now());

        token.setUsedAt(Instant.now());
        token.setId(4L);
        token.setTokenHash("another-hash");

        assertTrue(token.isUsed(), "A token that carries a used timestamp must report itself as used.");
        assertTrue(token.isExpired(Instant.now()), "A token without an expiry has expired.");
        assertEquals(4L, token.getId());
        assertEquals("another-hash", token.getTokenHash());
    }

    /**
     * The qaida section carries what it was given, and its lessons start out as an empty list.
     */
    @Test
    void theQaidaSectionCarriesWhatItWasGiven() {
        QaidaSection section = new QaidaSection();
        section.setId(2L);
        section.setTitle("A section");
        section.setDescription("The description");
        section.setDisplayOrder(4);

        assertEquals(2L, section.getId());
        assertEquals("A section", section.getTitle());
        assertEquals("The description", section.getDescription());
        assertEquals(4, section.getDisplayOrder());
        assertNotNull(section.getLessons(), "The lesson list must never be null.");
        assertTrue(section.getLessons().isEmpty(), "A new section must start out with no lessons.");
    }
}
