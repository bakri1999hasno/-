package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String passwordHash;  // ✅ تخزين مشفر

    @Column(unique = true, nullable = false)
    private String email;

    private String fullName;
    private Boolean isActive = true;

    // ✅ ميزات أمنية محسنة
    private Integer failedLoginAttempts = 0;
    private LocalDateTime lockedUntil;

    // ✅ تتبع آخر نشاط
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;

    // ✅ أدوار المستخدم
    private String role = "USER";  // USER, ADMIN

    // ✅ التوكنات
    private String refreshToken;
    private LocalDateTime refreshTokenExpiry;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Integer version;  // ✅ قفل متفائل
}
