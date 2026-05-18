package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders", indexes = {
        @Index(name = "idx_user_id", columnList = "userId"),
        @Index(name = "idx_status", columnList = "status"),
        @Index(name = "idx_created_at", columnList = "createdAt")
})
@Data
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    private Double unitPrice;
    private Double totalAmount;
    private Double discountAmount = 0.0;
    private Double finalAmount;

    // ✅ حالات متعددة
    @Enumerated(EnumType.STRING)
    private OrderStatus status = OrderStatus.PENDING;

    // ✅ معلومات الدفع
    private String paymentMethod;  // WALLET, CREDIT_CARD, CASH
    private String transactionId;
    private LocalDateTime paymentDate;

    // ✅ معلومات الشحن
    private String shippingAddress;
    private String trackingNumber;
    private LocalDateTime shippedAt;
    private LocalDateTime deliveredAt;

    // ✅ للتحليلات
    private String assignedServer;  // أي خادم عالج الطلب
    private Long processingTimeMs;   // وقت المعالجة بالمللي ثانية

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Integer version;  // ✅ قفل متفائل

    public enum OrderStatus {
        PENDING, PROCESSING, COMPLETED, FAILED, CANCELLED, SHIPPED, DELIVERED
    }
}