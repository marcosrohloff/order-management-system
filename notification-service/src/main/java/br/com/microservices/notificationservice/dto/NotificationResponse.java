package br.com.microservices.notificationservice.dto;

import br.com.microservices.notificationservice.enums.NotificationStatus;
import br.com.microservices.notificationservice.enums.NotificationType;

import java.time.LocalDateTime;

public record NotificationResponse(
        Long id,
        Long userId,
        String  title,
        String message,
        NotificationType type,
        NotificationStatus status,
        LocalDateTime createdAt,
        LocalDateTime readAt
) {
}