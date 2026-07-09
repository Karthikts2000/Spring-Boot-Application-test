package com.ems.notification.dto;

import com.ems.notification.entity.NotificationChannel;
import com.ems.notification.entity.NotificationStatus;
import com.ems.notification.entity.NotificationType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/**
 * API representation of a persisted {@link com.ems.notification.entity.Notification}.
 */
@Schema(description = "A notification record")
public record NotificationResponse(
        Long id,
        String recipient,
        NotificationType type,
        NotificationChannel channel,
        String subject,
        String message,
        NotificationStatus status,
        LocalDateTime createdAt,
        LocalDateTime sentAt
) {
}
