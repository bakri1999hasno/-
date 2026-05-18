package com.example.ahmad1234.Service;

import com.example.ahmad1234.Dto.LoginRequest;
import com.example.ahmad1234.Dto.RegisterRequest;
import com.example.ahmad1234.exception.BusinessException;
import com.example.ahmad1234.Model.User;
import com.example.ahmad1234.Repository.UserRepository;
import com.example.ahmad1234.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;

    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BusinessException("Invalid credentials"));

        // التحقق من قفل الحساب
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new BusinessException("Account is locked. Try again later.");
        }

        // التحقق من كلمة المرور
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);

            if (user.getFailedLoginAttempts() >= MAX_FAILED_ATTEMPTS) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));
                log.warn("Account {} locked due to too many failed attempts", user.getUsername());
            }

            userRepository.save(user);
            throw new BusinessException("Invalid credentials");
        }

        // إعادة تعيين المحاولات الفاشلة
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);

        // إنشاء JWT
        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());
        log.info("User {} logged in successfully", user.getUsername());

        return token;
    }

    public User register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Username already exists");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("Email already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setFullName(request.getFullName());
        user.setIsActive(true);
        user.setRole("USER");
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    public void logout(String token) {
        jwtTokenProvider.invalidateToken(token);
        log.info("User logged out");
    }

    public Long validateToken(String token) {
        return jwtTokenProvider.validateTokenAndGetUserId(token);
    }
}
