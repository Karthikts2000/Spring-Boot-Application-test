package com.ems.notification.repository;

import com.ems.notification.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Notification} entities.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Return the notification history for a given recipient, most recent first.
     *
     * @param recipient the recipient identifier / email
     * @param pageable  pagination information
     * @return a page of notifications
     */
    Page<Notification> findByRecipientOrderByCreatedAtDesc(String recipient, Pageable pageable);
}
