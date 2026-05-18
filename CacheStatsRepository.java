package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.CacheStats;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface CacheStatsRepository extends JpaRepository<CacheStats, Long> {

    Optional<CacheStats> findByProductId(Long productId);

    @Modifying
    @Transactional
    @Query("UPDATE CacheStats c SET c.hitCount = c.hitCount + 1, c.lastHitAt = CURRENT_TIMESTAMP WHERE c.productId = :productId")
    int incrementHit(@Param("productId") Long productId);

    @Modifying
    @Transactional
    @Query("UPDATE CacheStats c SET c.missCount = c.missCount + 1, c.lastMissAt = CURRENT_TIMESTAMP WHERE c.productId = :productId")
    int incrementMiss(@Param("productId") Long productId);

    @Query("SELECT COALESCE(SUM(c.hitCount), 0) FROM CacheStats c")
    Long getTotalHits();

    @Query("SELECT COALESCE(SUM(c.missCount), 0) FROM CacheStats c")
    Long getTotalMisses();
}