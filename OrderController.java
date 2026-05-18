package com.example.ahmad1234.Controller;

import com.example.ahmad1234.Dto.ApiResponse;
import com.example.ahmad1234.Dto.OrderRequest;
import com.example.ahmad1234.Service.AuthService;
import com.example.ahmad1234.Service.LoadBalancerService;
import com.example.ahmad1234.Service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final AuthService authService;
    private final LoadBalancerService loadBalancerService;

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<?>> createOrder(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody OrderRequest request) {

        // التحقق من التوكن
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Missing or invalid token", null));
        }

        String token = authHeader.substring(7);
        Long userId = authService.validateToken(token);

        if (userId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Invalid or expired token", null));
        }

        // توزيع الحمل
        String server = loadBalancerService.getWeightedServer();
        log.info("Order request from user {} routed to {}", userId, server);

        var order = orderService.placeOrder(userId, request);

        return ResponseEntity.ok(new ApiResponse<>(true, "Order created successfully", Map.of(
                "orderId", order.getId(),
                "status", order.getStatus(),
                "totalAmount", order.getTotalAmount(),
                "server", server
        )));
    }

    @GetMapping("/my-orders")
    public ResponseEntity<ApiResponse<?>> getMyOrders(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Missing or invalid token", null));
        }

        String token = authHeader.substring(7);
        Long userId = authService.validateToken(token);

        if (userId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Invalid or expired token", null));
        }

        var orders = orderService.getUserOrders(userId, page, size);
        return ResponseEntity.ok(new ApiResponse<>(true, "Orders retrieved successfully", orders));
    }
}