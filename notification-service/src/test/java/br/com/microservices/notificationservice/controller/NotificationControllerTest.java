package br.com.microservices.notificationservice.controller;

import br.com.microservices.notificationservice.exception.GlobalExceptionHandler;
import br.com.microservices.notificationservice.exception.NotificationNotFoundException;
import br.com.microservices.notificationservice.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

class NotificationControllerTest {

    private final NotificationService notificationService = mock(NotificationService.class);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = standaloneSetup(new NotificationController(notificationService))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void returnsNotFoundWhenNotificationDoesNotExist() throws Exception {
        when(notificationService.markAsRead(42L))
                .thenThrow(new NotificationNotFoundException("Notification not found with Id: 42"));

        mockMvc.perform(patch("/api/notifications/42/read"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsValidationErrorsForInvalidNotificationRequest() throws Exception {
        mockMvc.perform(post("/api/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":null,"title":"","message":"","type":null}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.userId").value("User ID is required"))
                .andExpect(jsonPath("$.title").value("Title is required"))
                .andExpect(jsonPath("$.message").value("Message is required"))
                .andExpect(jsonPath("$.type").value("Notification type is required"));
    }
}