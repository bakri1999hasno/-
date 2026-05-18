package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Integer stock;  // ✅ مع @Version للحماية

    private String category;
    private String imageUrl;
    private Boolean isAvailable = true;

    // ✅ ميزات جديدة
    private Integer salesCount = 0;  // عدد المبيعات
    private Double rating = 0.0;     // التقييم
    private Integer reviewCount = 0;  // عدد المراجعات

    // ✅ دعم التخزين المؤقت
    private LocalDateTime lastSoldAt;
    private Integer cacheHitCount = 0;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Version
    private Integer version;  // ✅ قفل متفائل مهم جداً للمخزون
}