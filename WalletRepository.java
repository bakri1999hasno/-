package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.UserWallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface WalletRepository extends JpaRepository<UserWallet, Long> {

    Optional<UserWallet> findByUserId(Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE UserWallet w SET w.balance = w.balance + :amount, w.totalDeposited = w.totalDeposited + :amount, w.lastUpdatedAt = CURRENT_TIMESTAMP WHERE w.userId = :userId")
    int deposit(@Param("userId") Long userId, @Param("amount") Double amount);

    @Modifying
    @Transactional
    @Query("UPDATE UserWallet w SET w.balance = w.balance - :amount, w.totalSpent = w.totalSpent + :amount, w.lastUpdatedAt = CURRENT_TIMESTAMP WHERE w.userId = :userId AND w.balance >= :amount")
    int withdraw(@Param("userId") Long userId, @Param("amount") Double amount);

    @Modifying
    @Transactional
    @Query("UPDATE UserWallet w SET w.frozenBalance = w.frozenBalance + :amount WHERE w.userId = :userId")
    int freezeBalance(@Param("userId") Long userId, @Param("amount") Double amount);

    @Modifying
    @Transactional
    @Query("UPDATE UserWallet w SET w.frozenBalance = w.frozenBalance - :amount WHERE w.userId = :userId")
    int unfreezeBalance(@Param("userId") Long userId, @Param("amount") Double amount);
}