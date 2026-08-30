package com.exelynt.booking.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Regression tests for the bug flagged in review: "Sort parameter is passed
 * directly to Sort.by() without validation... JPA will throw an
 * InvalidDataAccessApiUsageException at runtime." An unknown sort field must
 * now yield a clean 400 Bad Request instead of an unhandled 500.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationSortValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void unknownSortFieldReturnsBadRequestNotServerError() throws Exception {
        mockMvc.perform(get("/api/reservations").param("sort", "'; DROP TABLE reservations; --,asc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void unrelatedEntityFieldIsRejected() throws Exception {
        // "password" is a real column (on User) but not whitelisted for Reservation sorting.
        mockMvc.perform(get("/api/reservations").param("sort", "password,asc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void whitelistedSortFieldIsAccepted() throws Exception {
        mockMvc.perform(get("/api/reservations").param("sort", "price,desc"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void missingSortParamUsesDefaultSuccessfully() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void invalidSortDirectionReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/reservations").param("sort", "price,sideways"))
                .andExpect(status().isBadRequest());
    }
}
