package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "notifications", indexes = {
        @Index(name = "idx_user_id_sent", columnList = "userId, isSent")
})
@Data
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private String title;
    private String message;
    private String body;  // نص طويل

    @Enumerated(EnumType.STRING)
    private NotificationType type;  // EMAIL, SMS, PUSH, IN_APP

    @Enumerated(EnumType.STRING)
    private NotificationPriority priority = NotificationPriority.NORMAL;  // HIGH, NORMAL, LOW

    private Boolean isRead = false;
    private Boolean isSent = false;
    private Integer retryCount = 0;
    private String errorMessage;

    // ✅ روابط وأزرار
    private String actionUrl;
    private String actionText;

    // ✅ معلومات إضافية
    private String metadata;  // JSON للبيانات الإضافية

    @CreationTimestamp
    private LocalDateTime createdAt;

    private LocalDateTime sentAt;
    private LocalDateTime readAt;

    public enum NotificationType {
        EMAIL, SMS, PUSH, IN_APP
    }

    public enum NotificationPriority {
        HIGH, NORMAL, LOW
    }
}