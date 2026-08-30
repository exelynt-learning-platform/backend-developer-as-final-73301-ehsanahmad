package com.exelynt.booking.controller;

import com.exelynt.booking.entity.*;
import com.exelynt.booking.repository.ReservationRepository;
import com.exelynt.booking.repository.ResourceRepository;
import com.exelynt.booking.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Regression / core-requirement tests: "Reservation Ownership: USER can
 * access only their own reservations; ADMIN can access all reservations."
 * Also verifies USER identity for a new reservation is always taken from
 * the JWT, never from the request body.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReservationOwnershipTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private ResourceRepository resourceRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private Long resourceId;
    private Long aliceReservationId;
    private Long bobReservationId;

    @BeforeEach
    void setUp() {
        reservationRepository.deleteAll();
        resourceRepository.deleteAll();
        userRepository.deleteAll();

        User alice = userRepository.save(User.builder()
                .username("alice").password(passwordEncoder.encode("pw")).role(Role.USER).build());
        User bob = userRepository.save(User.builder()
                .username("bob").password(passwordEncoder.encode("pw")).role(Role.USER).build());

        BookableResource resource = resourceRepository.save(BookableResource.builder()
                .name("Room 1").type("ROOM").pricePerHour(new BigDecimal("10.00")).available(true).build());
        resourceId = resource.getId();

        aliceReservationId = reservationRepository.save(Reservation.builder()
                .resource(resource).user(alice)
                .startTime(LocalDateTime.now().plusDays(1))
                .endTime(LocalDateTime.now().plusDays(1).plusHours(2))
                .status(ReservationStatus.PENDING)
                .price(new BigDecimal("20.00"))
                .build()).getId();

        bobReservationId = reservationRepository.save(Reservation.builder()
                .resource(resource).user(bob)
                .startTime(LocalDateTime.now().plusDays(2))
                .endTime(LocalDateTime.now().plusDays(2).plusHours(3))
                .status(ReservationStatus.PENDING)
                .price(new BigDecimal("30.00"))
                .build()).getId();
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void userCannotViewAnotherUsersReservation() throws Exception {
        mockMvc.perform(get("/api/reservations/" + bobReservationId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void userCanViewOwnReservation() throws Exception {
        mockMvc.perform(get("/api/reservations/" + aliceReservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void userListOnlyReturnsOwnReservations() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].username", everyItem(is("alice"))))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminListReturnsAllReservations() throws Exception {
        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void userCannotDeleteAnotherUsersReservation() throws Exception {
        mockMvc.perform(delete("/api/reservations/" + bobReservationId))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void reservationIdentityIsTakenFromJwtNotRequestBody() throws Exception {
        // Even if a malicious client sets an arbitrary resourceId-adjacent field,
        // there is no userId field accepted in the request DTO at all - the
        // reservation must always be created under the authenticated principal.
        Map<String, Object> body = Map.of(
                "resourceId", resourceId,
                "startTime", LocalDateTime.now().plusDays(5).toString(),
                "endTime", LocalDateTime.now().plusDays(5).plusHours(1).toString());

        mockMvc.perform(post("/api/reservations")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("alice"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void userCanCancelOwnPendingReservation() throws Exception {
        Map<String, Object> body = Map.of("status", "CANCELLED");
        mockMvc.perform(put("/api/reservations/" + aliceReservationId + "/status")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    @WithMockUser(username = "alice", roles = "USER")
    void userCannotConfirmOwnReservation() throws Exception {
        // Only ADMIN may set CONFIRMED.
        Map<String, Object> body = Map.of("status", "CONFIRMED");
        mockMvc.perform(put("/api/reservations/" + aliceReservationId + "/status")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminCanConfirmAnyReservation() throws Exception {
        Map<String, Object> body = Map.of("status", "CONFIRMED");
        mockMvc.perform(put("/api/reservations/" + bobReservationId + "/status")
                        .contentType("application/json")
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMED"));
    }
}
