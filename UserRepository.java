package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    List<User> findByIsActiveTrue();

    // ✅ قفل الحسابات غير النشطة لفترة طويلة
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :date AND u.isActive = true")
    List<User> findInactiveUsers(@Param("date") LocalDateTime date);

    // ✅ زيادة محاولات الفشل
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.failedLoginAttempts = u.failedLoginAttempts + 1 WHERE u.username = :username")
    int incrementFailedAttempts(@Param("username") String username);

    // ✅ إعادة تعيين محاولات الفشل
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.failedLoginAttempts = 0, u.lockedUntil = null WHERE u.username = :username")
    int resetFailedAttempts(@Param("username") String username);

    // ✅ قفل الحساب
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lockedUntil = :lockUntil WHERE u.username = :username")
    int lockAccount(@Param("username") String username, @Param("lockUntil") LocalDateTime lockUntil);

    // ✅ تحديث آخر تسجيل دخول
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime, u.lastLoginIp = :ip WHERE u.id = :userId")
    int updateLastLogin(@Param("userId") Long userId,
                        @Param("loginTime") LocalDateTime loginTime,
                        @Param("ip") String ip);

    // ✅ حفظ Refresh Token
    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.refreshToken = :token, u.refreshTokenExpiry = :expiry WHERE u.id = :userId")
    int updateRefreshToken(@Param("userId") Long userId,
                           @Param("token") String token,
                           @Param("expiry") LocalDateTime expiry);
}