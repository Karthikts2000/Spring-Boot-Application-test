package com.ems.notification.util;

import com.ems.notification.dto.NotificationResponse;
import com.ems.notification.entity.Notification;
import org.springframework.stereotype.Component;

/**
 * Plain mapper converting between {@link Notification} entities and API DTOs.
 */
@Component
public class NotificationMapper {

    /**
     * Convert a persisted entity into its API representation.
     *
     * @param entity the notification entity (must not be {@code null})
     * @return the response DTO
     */
    public NotificationResponse toResponse(Notification entity) {
        return new NotificationResponse(
                entity.getId(),
                entity.getRecipient(),
                entity.getType(),
                entity.getChannel(),
                entity.getSubject(),
                entity.getMessage(),
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getSentAt()
        );
    }
}
