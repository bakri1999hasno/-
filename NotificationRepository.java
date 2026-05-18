package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    Page<Notification> findByUserId(Long userId, Pageable pageable);

    List<Notification> findByIsSentFalseAndRetryCountLessThan(@Param("maxRetries") int maxRetries);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isRead = true, n.readAt = CURRENT_TIMESTAMP WHERE n.userId = :userId AND n.id = :notificationId")
    int markAsRead(@Param("userId") Long userId, @Param("notificationId") Long notificationId);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.isSent = true, n.sentAt = CURRENT_TIMESTAMP WHERE n.id = :id")
    int markAsSent(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Notification n SET n.retryCount = n.retryCount + 1, n.errorMessage = :error WHERE n.id = :id")
    int incrementRetry(@Param("id") Long id, @Param("error") String error);

    long countByUserIdAndIsReadFalse(Long userId);
}