package com.tyme.notification.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tyme.notification.dto.NotificationRequest;
import com.tyme.notification.exception.NotificationException;
import com.tyme.notification.exception.UserNotFoundException;
import com.tyme.notification.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(NotificationController.class)
class NotificationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private NotificationService notificationService;

    @Test
    @DisplayName("Should return 202 ACCEPTED when payload is valid")
    void successFlow() throws Exception {
        UUID userId = UUID.randomUUID();
        NotificationRequest request = new NotificationRequest(userId, "Test Message");

        mockMvc.perform(post("/api/v1/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted())
                .andExpect(content().string("Notification request processed successfully"));

        verify(notificationService).processNotification(eq(userId), eq("Test Message"));
    }

    @Test
    @DisplayName("Should return 400 BAD REQUEST when userId is missing")
    void missingUserId() throws Exception {
        NotificationRequest request = new NotificationRequest(null, "Message");

        mockMvc.perform(post("/api/v1/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should return 404 NOT FOUND with ApiError body when user doesn't exist")
    void userNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        NotificationRequest request = new NotificationRequest(userId, "Message");

        doThrow(new UserNotFoundException("User not found")).when(notificationService)
                .processNotification(eq(userId), any());

        mockMvc.perform(post("/api/v1/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.status").value("404"))
                .andExpect(jsonPath("$.message").value("User not found"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Should return 400 BAD REQUEST with ApiError body when notification logic fails")
    void notificationFailure() throws Exception {
        UUID userId = UUID.randomUUID();
        NotificationRequest request = new NotificationRequest(userId, "Message");

        doThrow(new NotificationException("User has no email address configured"))
                .when(notificationService).processNotification(eq(userId), any());

        mockMvc.perform(post("/api/v1/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.status").value("400"))
                .andExpect(jsonPath("$.message").value("User has no email address configured"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("Should return 500 INTERNAL SERVER ERROR with ApiError body when an unexpected error occurs")
    void unexpectedError() throws Exception {
        UUID userId = UUID.randomUUID();
        NotificationRequest request = new NotificationRequest(userId, "Message");

        // Simulating a generic unexpected error (e.g. Database down, NullPointerException, etc.)
        doThrow(new RuntimeException("Database connection failed"))
                .when(notificationService).processNotification(eq(userId), any());

        mockMvc.perform(post("/api/v1/notifications/send")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.status").value("500"))
                .andExpect(jsonPath("$.message").value("An unexpected error occurred"))
                .andExpect(jsonPath("$.timestamp").exists());
    }
}