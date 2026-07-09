package com.ems.notification.service.impl;

import com.ems.notification.entity.Notification;
import com.ems.notification.service.NotificationDispatcher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * DEFAULT {@link NotificationDispatcher} that "sends" a notification by logging it.
 *
 * <p>This is a stand-in for a real channel implementation. To send genuine emails you would
 * add a bean such as:</p>
 * <pre>{@code
 * @Component
 * class EmailNotificationDispatcher implements NotificationDispatcher {
 *     private final JavaMailSender mailSender; // spring-boot-starter-mail
 *     public boolean dispatch(Notification n) { ...mailSender.send(...); return true; }
 * }
 * }</pre>
 * <p>This is the default dispatcher. A custom dispatcher can replace it by being
 * declared as {@code @Primary} (or by injecting a specific qualifier).</p>
 */
@Slf4j
@Component
public class LoggingNotificationDispatcher implements NotificationDispatcher {

    @Override
    public boolean dispatch(Notification notification) {
        try {
            log.info("Dispatching notification via {} -> recipient='{}' | subject='{}' | message='{}'",
                    notification.getChannel(),
                    notification.getRecipient(),
                    notification.getSubject(),
                    notification.getMessage());
            // A real implementation would call an SMTP server / SMS gateway / push service here.
            return true;
        } catch (Exception ex) {
            log.error("Failed to dispatch notification to '{}': {}",
                    notification.getRecipient(), ex.getMessage(), ex);
            return false;
        }
    }
}
