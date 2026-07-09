package com.ems.notification.service;

import com.ems.notification.entity.Notification;
import com.ems.notification.entity.NotificationChannel;
import com.ems.notification.entity.NotificationStatus;
import com.ems.notification.entity.NotificationType;
import com.ems.notification.event.EmployeeCreatedEvent;
import com.ems.notification.event.NotificationEventPublisher;
import com.ems.notification.repository.NotificationRepository;
import com.ems.notification.service.impl.NotificationServiceImpl;
import com.ems.notification.util.NotificationMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link NotificationServiceImpl}, focusing on event handling behaviour.
 */
@ExtendWith(MockitoExtension.class)
class NotificationServiceImplTest {

    @Mock
    private NotificationRepository repository;

    @Mock
    private NotificationDispatcher dispatcher;

    @Mock
    private NotificationEventPublisher eventPublisher;

    // Use the real mapper (plain, no dependencies).
    private final NotificationMapper mapper = new NotificationMapper();

    private NotificationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new NotificationServiceImpl(repository, dispatcher, eventPublisher, mapper);
    }

    @Test
    void process_employeeCreatedEvent_persistsSentNotificationAndInvokesDispatcher() {
        // given
        EmployeeCreatedEvent event = EmployeeCreatedEvent.of(101L, "EMP-101", "Jane Doe", "jane.doe@ems.com");
        // repository.save returns its argument (assigning an id on the first save)
        when(repository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            if (n.getId() == null) {
                n.setId(1L);
            }
            return n;
        });
        when(dispatcher.dispatch(any(Notification.class))).thenReturn(true);

        // when
        Notification result = service.process(event);

        // then: dispatcher was invoked exactly once
        verify(dispatcher, times(1)).dispatch(any(Notification.class));

        // and: a SENT notification of the right type/channel was persisted
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);
        verify(repository, times(2)).save(captor.capture());
        Notification persisted = captor.getValue();

        assertThat(result.getStatus()).isEqualTo(NotificationStatus.SENT);
        assertThat(result.getSentAt()).isNotNull();
        assertThat(persisted.getType()).isEqualTo(NotificationType.EMPLOYEE_CREATED);
        assertThat(persisted.getChannel()).isEqualTo(NotificationChannel.EMAIL);
        assertThat(persisted.getRecipient()).isEqualTo("jane.doe@ems.com");
        assertThat(persisted.getSubject()).contains("Jane Doe");
        assertThat(persisted.getMessage()).contains("EMP-101");
    }

    @Test
    void process_whenDispatcherFails_marksNotificationFailed() {
        // given
        EmployeeCreatedEvent event = EmployeeCreatedEvent.of(102L, "EMP-102", "John Roe", "john.roe@ems.com");
        when(repository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));
        when(dispatcher.dispatch(any(Notification.class))).thenReturn(false);

        // when
        Notification result = service.process(event);

        // then
        verify(dispatcher, times(1)).dispatch(any(Notification.class));
        assertThat(result.getStatus()).isEqualTo(NotificationStatus.FAILED);
        assertThat(result.getSentAt()).isNull();
    }

    @Test
    void notifyEmployeeCreated_publishesEventOnPluggableSeam() {
        // given
        when(repository.save(any(Notification.class))).thenAnswer(inv -> {
            Notification n = inv.getArgument(0);
            n.setId(5L);
            return n;
        });
        when(dispatcher.dispatch(any(Notification.class))).thenReturn(true);

        // when
        var response = service.notifyEmployeeCreated(
                new com.ems.notification.dto.EmployeeCreatedRequest(101L, "EMP-101", "Jane Doe", "jane.doe@ems.com"));

        // then: the event was broadcast so future broker/observers can react
        verify(eventPublisher, times(1)).publish(any(EmployeeCreatedEvent.class));
        assertThat(response.status()).isEqualTo(NotificationStatus.SENT);
        assertThat(response.type()).isEqualTo(NotificationType.EMPLOYEE_CREATED);
    }
}
