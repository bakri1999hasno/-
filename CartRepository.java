package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserId(Long userId);

    Optional<CartItem> findByUserIdAndProductId(Long userId, Long productId);

    @Modifying
    @Transactional
    void deleteByUserIdAndProductId(Long userId, Long productId);

    @Modifying
    @Transactional
    void deleteByUserId(Long userId);

    @Query("SELECT COUNT(c) FROM CartItem c WHERE c.userId = :userId")
    int getCartItemCount(@Param("userId") Long userId);

    @Query("SELECT SUM(c.quantity * c.priceAtAdd) FROM CartItem c WHERE c.userId = :userId")
    Double getCartTotal(@Param("userId") Long userId);
}
