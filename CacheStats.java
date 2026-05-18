package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "cache_stats")
@Data
public class CacheStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String cacheKey;
    private Long productId;
    private Integer hitCount = 0;
    private Integer missCount = 0;

    private LocalDateTime lastHitAt;
    private LocalDateTime lastMissAt;

    @CreationTimestamp
    private LocalDateTime createdAt;
}