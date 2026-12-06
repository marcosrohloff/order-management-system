package br.com.microservices.notificationservice.service;

import br.com.microservices.notificationservice.dto.NotificationRequest;
import br.com.microservices.notificationservice.dto.NotificationResponse;
import br.com.microservices.notificationservice.entity.Notification;
import br.com.microservices.notificationservice.enums.NotificationStatus;
import br.com.microservices.notificationservice.enums.NotificationType;
import br.com.microservices.notificationservice.exception.NotificationNotFoundException;
import br.com.microservices.notificationservice.repository.NotificationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void createsUnreadNotification() {
        LocalDateTime createdAt = LocalDateTime.now();
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> {
            Notification notification = invocation.getArgument(0);
            notification.setId(42L);
            notification.setCreatedAt(createdAt);
            return notification;
        });

        NotificationResponse response = notificationService.createNotification(
                new NotificationRequest(7L, "Order update", "Your order was created", NotificationType.ORDER_CREATED));

        assertEquals(42L, response.id());
        assertEquals(7L, response.userId());
        assertEquals(NotificationStatus.UNREAD, response.status());
        assertEquals(createdAt, response.createdAt());
    }

    @Test
    void listsUnreadNotificationsForUser() {
        Notification notification = notification(42L, NotificationStatus.UNREAD);
        when(notificationRepository.findByUserIdAndStatusOrderByCreatedAtDesc(7L, NotificationStatus.UNREAD))
                .thenReturn(List.of(notification));

        List<NotificationResponse> responses = notificationService.getUnreadNotifications(7L);

        assertEquals(1, responses.size());
        assertEquals(42L, responses.getFirst().id());
        assertEquals(NotificationStatus.UNREAD, responses.getFirst().status());
        verify(notificationRepository).findByUserIdAndStatusOrderByCreatedAtDesc(7L, NotificationStatus.UNREAD);
    }

    @Test
    void marksNotificationReadOnlyOnce() {
        Notification notification = notification(42L, NotificationStatus.UNREAD);
        when(notificationRepository.findById(42L)).thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        NotificationResponse firstResponse = notificationService.markAsRead(42L);
        LocalDateTime readAt = firstResponse.readAt();
        NotificationResponse secondResponse = notificationService.markAsRead(42L);

        assertEquals(NotificationStatus.READ, firstResponse.status());
        assertNotNull(readAt);
        assertEquals(readAt, secondResponse.readAt());
        verify(notificationRepository, org.mockito.Mockito.times(2)).save(notification);
    }

    @Test
    void throwsWhenMarkingMissingNotificationAsRead() {
        when(notificationRepository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(NotificationNotFoundException.class, () -> notificationService.markAsRead(42L));
    }

    private Notification notification(Long id, NotificationStatus status) {
        Notification notification = new Notification();
        notification.setId(id);
        notification.setUserId(7L);
        notification.setTitle("Order update");
        notification.setMessage("Your order was created");
        notification.setType(NotificationType.ORDER_CREATED);
        notification.setStatus(status);
        notification.setCreatedAt(LocalDateTime.now());
        return notification;
    }
}