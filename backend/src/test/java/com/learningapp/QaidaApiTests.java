package com.learningapp;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningapp.model.QaidaSection;
import com.learningapp.model.User;
import com.learningapp.model.UserRole;
import com.learningapp.repository.QaidaSectionRepository;
import com.learningapp.repository.UserRepository;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class QaidaApiTests {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private QaidaSectionRepository sectionRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Test
        @Order(1)
    void seededSectionsAreOrderedAndReadableByUserAndAdminOnlyWithJwt() throws Exception {
        User user = createUser("qaida-reader", UserRole.USER);
        User admin = createUser("qaida-reader-admin", UserRole.ADMIN);
        String userToken = loginToken(user.getUsername());
        String adminToken = loginToken(admin.getUsername());
        List<String> expected = List.of(
                "The Alphabets", "Joint Letters", "Muqattiat Letters", "Movements (Harakat)",
                "Tanween", "Standing Fatha, Kasrah and Dhumma", "Madd", "Maddo Leen",
                "Sakoon / Jazm", "Tasheed", "Tasheed with Sakoon", "Tasheed with Madd",
                "Reading Practice / Exercises", "Review of Rules");

        mockMvc.perform(get("/api/qaida/sections")).andExpect(status().isUnauthorized());
        MvcResult userResult = mockMvc.perform(get("/api/qaida/sections")
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk()).andReturn();
        mockMvc.perform(get("/api/qaida/sections").header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk());

        JsonNode sections = objectMapper.readTree(userResult.getResponse().getContentAsString());
        assertEquals(14, sections.size());
        for (int index = 0; index < expected.size(); index++) {
            assertEquals(expected.get(index), sections.get(index).get("title").asText());
            assertEquals(index + 1, sections.get(index).get("order").asInt());
        }
        mockMvc.perform(get("/api/qaida/sections/{id}", sections.get(0).get("id").asLong())
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Alphabets"));
    }

    @Test
        @Order(2)
    void adminCanCreateUpdateAndDeleteSectionsAndUserCannotManageThem() throws Exception {
        User user = createUser("qaida-section-user", UserRole.USER);
        User admin = createUser("qaida-section-admin", UserRole.ADMIN);
        String userToken = loginToken(user.getUsername());
        String adminToken = loginToken(admin.getUsername());
        int order = nextSectionOrder();
        String createBody = sectionJson("Admin section", "Admin description", order);

        mockMvc.perform(post("/api/admin/qaida/sections")
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/qaida/sections")
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isForbidden());

        MvcResult createdResult = mockMvc.perform(post("/api/admin/qaida/sections")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Admin section"))
                .andReturn();
        long sectionId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/admin/qaida/sections/{id}", sectionId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(sectionJson("Updated section", "Updated description", order + 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated section"))
                .andExpect(jsonPath("$.order").value(order + 1));
        mockMvc.perform(put("/api/admin/qaida/sections/{id}", sectionId)
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON).content(createBody))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/admin/qaida/sections/{id}", sectionId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/admin/qaida/sections/{id}", sectionId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/admin/qaida/sections")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Bad order\",\"description\":\"Bad\",\"order\":0}"))
                .andExpect(status().isBadRequest());
    }

        @Test
        @Order(3)
    void adminManagesLessonsAndUsersReadOnlyPublishedLessonsInOrder() throws Exception {
        User user = createUser("qaida-lesson-user", UserRole.USER);
        User admin = createUser("qaida-lesson-admin", UserRole.ADMIN);
        String userToken = loginToken(user.getUsername());
        String adminToken = loginToken(admin.getUsername());
        QaidaSection section = saveSection("Lesson API test section");

        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lessonJson(section.getId(), "Second lesson", 2, true, "Lesson content two")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lessonJson(section.getId(), "First lesson", 1, true, "Lesson content one")))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lessonJson(section.getId(), "Draft lesson", 3, false, "")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/qaida/sections/{id}/lessons", section.getId()))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lessonJson(section.getId(), "User lesson", 4, true, "Content")))
                .andExpect(status().isForbidden());
        MvcResult publishedResult = mockMvc.perform(get("/api/qaida/sections/{id}/lessons", section.getId())
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk()).andReturn();
        JsonNode publishedLessons = objectMapper.readTree(publishedResult.getResponse().getContentAsString());
        assertEquals(2, publishedLessons.size());
        assertEquals("First lesson", publishedLessons.get(0).get("title").asText());
        assertEquals(1, publishedLessons.get(0).get("order").asInt());

        long firstLessonId = publishedLessons.get(0).get("id").asLong();
        mockMvc.perform(get("/api/qaida/lessons/{id}", firstLessonId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sectionId").value(section.getId()))
                .andExpect(jsonPath("$.content").value("Lesson content one"));

        mockMvc.perform(get("/api/qaida/sections/{id}", 999999)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/qaida/sections/{id}/lessons", 999999)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/qaida/lessons/{id}", 999999)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isNotFound());

        MvcResult adminList = mockMvc.perform(get("/api/admin/qaida/lessons")
                        .param("sectionId", section.getId().toString())
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isOk()).andReturn();
        JsonNode allLessons = objectMapper.readTree(adminList.getResponse().getContentAsString());
        assertEquals(3, allLessons.size());

        String updated = lessonJson(section.getId(), "Edited lesson", 1, true, "Updated lesson content");
        mockMvc.perform(put("/api/admin/qaida/lessons/{id}", firstLessonId)
                        .header("Authorization", bearer(userToken))
                        .contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isForbidden());
        mockMvc.perform(put("/api/admin/qaida/lessons/{id}", firstLessonId)
                        .header("Authorization", bearer(adminToken))
                        .contentType(MediaType.APPLICATION_JSON).content(updated))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Edited lesson"));
        mockMvc.perform(delete("/api/admin/qaida/lessons/{id}", firstLessonId)
                        .header("Authorization", bearer(userToken)))
                .andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/admin/qaida/lessons/{id}", firstLessonId)
                        .header("Authorization", bearer(adminToken)))
                .andExpect(status().isNoContent());
    }

        @Test
        @Order(4)
    void adminLessonCreateRejectsInvalidSectionAndDuplicateOrder() throws Exception {
        User admin = createUser("qaida-validation-admin", UserRole.ADMIN);
        String token = loginToken(admin.getUsername());
        QaidaSection section = saveSection("Lesson validation test section");

        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lessonJson(999999L, "Missing section", 1, false, "")))
                .andExpect(status().isNotFound());
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sectionId\":" + section.getId() + ",\"title\":\"Bad order\",\"description\":\"Bad\",\"order\":0}"))
                .andExpect(status().isBadRequest());
        String body = lessonJson(section.getId(), "Ordered lesson", 1, true, "Content");
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(token)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(token)).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/admin/qaida/lessons")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(lessonJson(section.getId(), "Empty published", 2, true, "")))
                .andExpect(status().isBadRequest());
    }

    private User createUser(String username, UserRole role) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(username + "@example.com");
        user.setPassword(passwordEncoder.encode("qaida-password-" + username));
        user.setRole(role);
        return userRepository.save(user);
    }

    private String loginToken(String username) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username, "password", "qaida-password-" + username))))
                .andExpect(status().isOk()).andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private int nextSectionOrder() {
        return sectionRepository.findAllByOrderByDisplayOrderAsc().stream()
                .mapToInt(QaidaSection::getDisplayOrder).max().orElse(0) + 1;
    }

        private QaidaSection saveSection(String title) {
                QaidaSection section = new QaidaSection();
                section.setTitle(title);
                section.setDescription(title + " description");
                section.setDisplayOrder(nextSectionOrder());
                return sectionRepository.save(section);
        }

    private String sectionJson(String title, String description, int order) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "title", title, "description", description, "order", order));
    }

    private String lessonJson(Long sectionId, String title, int order, boolean published, String content) throws Exception {
        return objectMapper.writeValueAsString(Map.of(
                "sectionId", sectionId,
                "title", title,
                "description", title + " description",
                "content", content,
                "order", order,
                "published", published));
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}
