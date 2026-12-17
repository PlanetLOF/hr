package com.acme.hr.notification.internal;

import com.acme.hr.notification.domain.Notification;
import com.acme.hr.notification.persistence.NotificationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock NotificationRepository notifications;
    NotificationService service;

    @BeforeEach
    void setUp() {
        service = new NotificationService(notifications);
    }

    @Test
    void createIsIdempotentByReference() {
        UUID employeeId = UUID.randomUUID();
        Notification existing = new Notification(employeeId, "T", "B", "ref-1");
        when(notifications.findByReference("ref-1")).thenReturn(Optional.of(existing));

        Notification result = service.create(employeeId, "T", "B", "ref-1");

        assertThat(result).isSameAs(existing);
        verify(notifications, never()).save(any());
    }

    @Test
    void createPersistsNewNotification() {
        UUID employeeId = UUID.randomUUID();
        when(notifications.findByReference("ref-2")).thenReturn(Optional.empty());
        when(notifications.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Notification result = service.create(employeeId, "Title", "Body", "ref-2");

        assertThat(result.getRecipientEmployeeId()).isEqualTo(employeeId);
        assertThat(result.getTitle()).isEqualTo("Title");
        assertThat(result.getReference()).isEqualTo("ref-2");
        verify(notifications).save(any(Notification.class));
    }

    @Test
    void markReadMarksNotification() {
        UUID id = UUID.randomUUID();
        Notification notification = new Notification(UUID.randomUUID(), "T", "B", "ref-3");
        when(notifications.findById(id)).thenReturn(Optional.of(notification));

        Notification result = service.markRead(id);

        assertThat(result.isRead()).isTrue();
        assertThat(result.getReadAt()).isNotNull();
    }
}
