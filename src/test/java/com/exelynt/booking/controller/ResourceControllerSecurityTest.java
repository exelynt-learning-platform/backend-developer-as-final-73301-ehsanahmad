package com.exelynt.booking.controller;

import com.exelynt.booking.entity.BookableResource;
import com.exelynt.booking.repository.ResourceRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Regression tests for the bug flagged in review: "USER can access the update
 * endpoint for resources... any authenticated user can update resources if
 * security config is misconfigured." These tests exercise the controller's
 * @PreAuthorize check directly, independent of SecurityConfig's URL matchers.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ResourceControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private Long resourceId;

    @BeforeEach
    void setUp() {
        BookableResource resource = BookableResource.builder()
                .name("Conference Room A")
                .type("ROOM")
                .description("Large room")
                .pricePerHour(new BigDecimal("25.00"))
                .available(true)
                .build();
        resourceId = resourceRepository.save(resource).getId();
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCannotCreateResource() throws Exception {
        Map<String, Object> body = Map.of(
                "name", "New Room", "type", "ROOM", "pricePerHour", 10.0, "available", true);
        mockMvc.perform(post("/api/resources")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCannotUpdateResource() throws Exception {
        Map<String, Object> body = Map.of(
                "name", "Hacked Name", "type", "ROOM", "pricePerHour", 999.0, "available", true);
        mockMvc.perform(put("/api/resources/" + resourceId)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCannotDeleteResource() throws Exception {
        mockMvc.perform(delete("/api/resources/" + resourceId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanUpdateResource() throws Exception {
        Map<String, Object> body = Map.of(
                "name", "Updated Name", "type", "ROOM", "pricePerHour", 30.0, "available", true);
        mockMvc.perform(put("/api/resources/" + resourceId)
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void userCanReadResources() throws Exception {
        mockMvc.perform(get("/api/resources"))
                .andExpect(status().isOk());
    }

    @Test
    void unauthenticatedRequestIsRejected() throws Exception {
        mockMvc.perform(get("/api/resources"))
                .andExpect(status().isUnauthorized());
    }
}
