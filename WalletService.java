package com.example.ahmad1234.Service;

import com.example.ahmad1234.exception.BusinessException;
import com.example.ahmad1234.Model.UserWallet;
import com.example.ahmad1234.Repository.WalletRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class WalletService {

    private final WalletRepository walletRepository;

    // ✅ الحصول على الرصيد
    public Double getBalance(Long userId) {
        return walletRepository.findByUserId(userId)
                .map(UserWallet::getBalance)
                .orElse(0.0);
    }

    // ✅ الحصول على الرصيد المتاح (غير المجمد)
    public Double getAvailableBalance(Long userId) {
        return walletRepository.findByUserId(userId)
                .map(wallet -> wallet.getBalance() - wallet.getFrozenBalance())
                .orElse(0.0);
    }

    // ✅ الحصول على الرصيد المجمد
    public Double getFrozenBalance(Long userId) {
        return walletRepository.findByUserId(userId)
                .map(UserWallet::getFrozenBalance)
                .orElse(0.0);
    }

    // ✅ إيداع رصيد (مع Retry للتعامل مع التضارب)
    @Transactional
    @Retryable(value = ObjectOptimisticLockingFailureException.class, maxAttempts = 3)
    public boolean deposit(Long userId, Double amount) {
        UserWallet wallet = walletRepository.findByUserId(userId)
                .orElseGet(() -> createNewWallet(userId));

        log.info("Depositing {} to user {} wallet. Current balance: {}", amount, userId, wallet.getBalance());

        wallet.setBalance(wallet.getBalance() + amount);
        wallet.setTotalDeposited(wallet.getTotalDeposited() + amount);

        walletRepository.save(wallet);
        log.info("Deposit successful. New balance for user {}: {}", userId, wallet.getBalance());

        return true;
    }

    // ✅ سحب رصيد (مع Retry)
    @Transactional
    @Retryable(value = ObjectOptimisticLockingFailureException.class, maxAttempts = 3)
    public boolean withdraw(Long userId, Double amount) {
        UserWallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Wallet not found for user: " + userId));

        if (wallet.getBalance() < amount) {
            log.warn("Insufficient balance for user {}. Balance: {}, Requested: {}", userId, wallet.getBalance(), amount);
            return false;
        }

        log.info("Withdrawing {} from user {} wallet. Current balance: {}", amount, userId, wallet.getBalance());

        wallet.setBalance(wallet.getBalance() - amount);
        wallet.setTotalWithdrawn(wallet.getTotalWithdrawn() + amount);

        walletRepository.save(wallet);
        log.info("Withdrawal successful. New balance for user {}: {}", userId, wallet.getBalance());

        return true;
    }

    // ✅ خصم رصيد (للطلبات)
    @Transactional
    @Retryable(value = ObjectOptimisticLockingFailureException.class, maxAttempts = 3)
    public boolean deductBalance(Long userId, Double amount) {
        UserWallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Wallet not found for user: " + userId));

        if (wallet.getBalance() < amount) {
            log.warn("Insufficient balance for user {}. Balance: {}, Requested: {}", userId, wallet.getBalance(), amount);
            return false;
        }

        wallet.setBalance(wallet.getBalance() - amount);
        wallet.setTotalSpent(wallet.getTotalSpent() + amount);

        walletRepository.save(wallet);
        log.info("Balance deducted for user {}: {}. New balance: {}", userId, amount, wallet.getBalance());

        return true;
    }

    // ✅ إضافة رصيد (للإسترداد)
    @Transactional
    public boolean addBalance(Long userId, Double amount) {
        return deposit(userId, amount);
    }

    // ✅ تجميد رصيد (للطلبات المعلقة)
    @Transactional
    public boolean freezeBalance(Long userId, Double amount) {
        UserWallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Wallet not found"));

        if (wallet.getBalance() - wallet.getFrozenBalance() < amount) {
            log.warn("Insufficient available balance to freeze for user {}", userId);
            return false;
        }

        wallet.setFrozenBalance(wallet.getFrozenBalance() + amount);
        walletRepository.save(wallet);

        log.info("Frozen {} for user {}. Total frozen: {}", amount, userId, wallet.getFrozenBalance());
        return true;
    }

    // ✅ إلغاء تجميد رصيد
    @Transactional
    public boolean unfreezeBalance(Long userId, Double amount) {
        UserWallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Wallet not found"));

        if (wallet.getFrozenBalance() < amount) {
            log.warn("Cannot unfreeze {} for user {}. Frozen balance: {}", amount, userId, wallet.getFrozenBalance());
            return false;
        }

        wallet.setFrozenBalance(wallet.getFrozenBalance() - amount);
        walletRepository.save(wallet);

        log.info("Unfrozen {} for user {}. Total frozen: {}", amount, userId, wallet.getFrozenBalance());
        return true;
    }

    // ✅ تحويل رصيد بين مستخدمين
    @Transactional
    public boolean transfer(Long fromUserId, Long toUserId, Double amount) {
        // خصم من المرسل
        boolean deducted = deductBalance(fromUserId, amount);
        if (!deducted) {
            log.warn("Transfer failed: insufficient balance for user {}", fromUserId);
            return false;
        }

        // إضافة للمستقبل
        try {
            deposit(toUserId, amount);
            log.info("Transfer successful: {} -> {} amount: {}", fromUserId, toUserId, amount);
            return true;
        } catch (Exception e) {
            // في حالة الفشل، إعادة المبلغ للمرسل
            addBalance(fromUserId, amount);
            log.error("Transfer failed: {}", e.getMessage());
            return false;
        }
    }

    // ✅ إحصائيات المحفظة
    public Map<String, Object> getWalletStats(Long userId) {
        UserWallet wallet = walletRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Wallet not found"));

        Map<String, Object> stats = new HashMap<>();
        stats.put("balance", wallet.getBalance());
        stats.put("availableBalance", wallet.getBalance() - wallet.getFrozenBalance());
        stats.put("frozenBalance", wallet.getFrozenBalance());
        stats.put("totalDeposited", wallet.getTotalDeposited());
        stats.put("totalWithdrawn", wallet.getTotalWithdrawn());
        stats.put("totalSpent", wallet.getTotalSpent());
        stats.put("lastUpdatedAt", wallet.getLastUpdatedAt());

        return stats;
    }

    // ✅ إنشاء محفظة جديدة لمستخدم
    private UserWallet createNewWallet(Long userId) {
        UserWallet wallet = new UserWallet();
        wallet.setUserId(userId);
        wallet.setBalance(0.0);
        wallet.setFrozenBalance(0.0);
        wallet.setTotalDeposited(0.0);
        wallet.setTotalWithdrawn(0.0);
        wallet.setTotalSpent(0.0);

        log.info("Creating new wallet for user: {}", userId);
        return walletRepository.save(wallet);
    }
}