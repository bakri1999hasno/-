package com.example.ahmad1234.Model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_wallets")
@Data
public class UserWallet {
    @Id
    private Long userId;

    @Column(nullable = false)
    private Double balance = 0.0;

    private Double frozenBalance = 0.0;  // رصيد مجمد للمشتريات المعلقة

    private Double totalDeposited = 0.0;   // إجمالي ما تم إيداعه
    private Double totalWithdrawn = 0.0;   // إجمالي ما تم سحبه
    private Double totalSpent = 0.0;       // إجمالي ما تم إنفاقه

    @UpdateTimestamp
    private LocalDateTime lastUpdatedAt;

    @Version
    private Integer version;  // ✅ قفل متفائل

    // ✅ تحقق من كفاية الرصيد
    @Transient
    public boolean hasSufficientBalance(Double amount) {
        return balance >= amount;
    }

    // ✅ تحقق من الرصيد المتاح (غير المجمد)
    @Transient
    public Double getAvailableBalance() {
        return balance - frozenBalance;
    }
}