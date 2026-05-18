package com.example.ahmad1234.Controller;

import com.example.ahmad1234.Dto.ApiResponse;
import com.example.ahmad1234.Service.AuthService;
import com.example.ahmad1234.Service.WalletService;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@RequiredArgsConstructor
@Slf4j
public class WalletController {

    private final WalletService walletService;
    private final AuthService authService;

    // ✅ جلب رصيد المحفظة
    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBalance(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Unauthorized", null));
        }

        Double balance = walletService.getBalance(userId);
        Double availableBalance = walletService.getAvailableBalance(userId);
        Double frozenBalance = walletService.getFrozenBalance(userId);

        return ResponseEntity.ok(new ApiResponse<>(true, "Balance retrieved", Map.of(
                "balance", balance,
                "availableBalance", availableBalance,
                "frozenBalance", frozenBalance,
                "userId", userId
        )));
    }

    // ✅ إيداع رصيد
    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<Map<String, Object>>> deposit(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody DepositRequest request) {

        Long userId = extractUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Unauthorized", null));
        }

        if (request.getAmount() == null || request.getAmount() <= 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Invalid amount", null));
        }

        boolean success = walletService.deposit(userId, request.getAmount());

        if (success) {
            Double newBalance = walletService.getBalance(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Deposit successful", Map.of(
                    "newBalance", newBalance,
                    "depositedAmount", request.getAmount()
            )));
        }

        return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Deposit failed", null));
    }

    // ✅ سحب رصيد
    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<Map<String, Object>>> withdraw(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody WithdrawRequest request) {

        Long userId = extractUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Unauthorized", null));
        }

        if (request.getAmount() == null || request.getAmount() <= 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Invalid amount", null));
        }

        boolean success = walletService.withdraw(userId, request.getAmount());

        if (success) {
            Double newBalance = walletService.getBalance(userId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Withdrawal successful", Map.of(
                    "newBalance", newBalance,
                    "withdrawnAmount", request.getAmount()
            )));
        }

        return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Insufficient balance", null));
    }

    // ✅ تحويل رصيد بين مستخدمين
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<Map<String, Object>>> transfer(
            @RequestHeader("Authorization") String authHeader,
            @RequestBody TransferRequest request) {

        Long fromUserId = extractUserId(authHeader);
        if (fromUserId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Unauthorized", null));
        }

        if (request.getToUserId() == null || request.getAmount() == null || request.getAmount() <= 0) {
            return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Invalid request", null));
        }

        boolean success = walletService.transfer(fromUserId, request.getToUserId(), request.getAmount());

        if (success) {
            Double newBalance = walletService.getBalance(fromUserId);
            return ResponseEntity.ok(new ApiResponse<>(true, "Transfer successful", Map.of(
                    "newBalance", newBalance,
                    "transferredAmount", request.getAmount(),
                    "toUserId", request.getToUserId()
            )));
        }

        return ResponseEntity.badRequest().body(new ApiResponse<>(false, "Transfer failed", null));
    }

    // ✅ الحصول على إحصائيات المحفظة
    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getWalletStats(
            @RequestHeader("Authorization") String authHeader) {

        Long userId = extractUserId(authHeader);
        if (userId == null) {
            return ResponseEntity.status(401).body(new ApiResponse<>(false, "Unauthorized", null));
        }

        Map<String, Object> stats = walletService.getWalletStats(userId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Wallet statistics", stats));
    }

    // ✅ دالة مساعدة لاستخراج userId من التوكن
    private Long extractUserId(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        String token = authHeader.substring(7);
        return authService.validateToken(token);
    }
}

// DTOs
class DepositRequest {
    private Double amount;
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}

class WithdrawRequest {
    private Double amount;
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}

class TransferRequest {
    private Long toUserId;
    private Double amount;
    public Long getToUserId() { return toUserId; }
    public void setToUserId(Long toUserId) { this.toUserId = toUserId; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
}