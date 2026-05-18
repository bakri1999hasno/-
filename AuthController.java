package com.example.ahmad1234.Controller;

import com.example.ahmad1234.Dto.ApiResponse;
import com.example.ahmad1234.Dto.LoginRequest;
import com.example.ahmad1234.Dto.RegisterRequest;
import com.example.ahmad1234.Service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.login(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Login successful", Map.of(
                "token", token,
                "tokenType", "Bearer",
                "expiresIn", 3600
        )));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<?>> register(@Valid @RequestBody RegisterRequest request) {
        var user = authService.register(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Registration successful", Map.of(
                "userId", user.getId(),
                "username", user.getUsername()
        )));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout(@RequestHeader("Authorization") String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            authService.logout(authHeader.substring(7));
        }
        return ResponseEntity.ok(new ApiResponse<>(true, "Logout successful", null));
    }
}
