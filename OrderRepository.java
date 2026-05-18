package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.Order;
import com.example.ahmad1234.Model.Order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
public interface OrderRepository extends JpaRepository<Order, Long> {
    // ✅ الدالة المطلوبة لـ BatchProcessingService
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findOrdersBetweenDates(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate,
                                       Pageable pageable);

    // ✅ نسخة بدون Pageable (لجلب كل الطلبات)
    @Query("SELECT o FROM Order o WHERE o.createdAt BETWEEN :startDate AND :endDate")
    List<Order> findOrdersBetweenDates(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);
    // ✅ استعلامات محسنة مع Pagination
    Page<Order> findByUserId(Long userId, Pageable pageable);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    // ✅ إحصائيات المبيعات
    @Query("SELECT COALESCE(SUM(o.finalAmount), 0) FROM Order o WHERE o.status = 'COMPLETED' AND o.createdAt BETWEEN :startDate AND :endDate")
    Double getTotalSalesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                     @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'COMPLETED' AND o.createdAt BETWEEN :startDate AND :endDate")
    Long getCompletedOrderCountBetweenDates(@Param("startDate") LocalDateTime startDate,
                                            @Param("endDate") LocalDateTime endDate);

    // ✅ متوسط قيمة الطلب
    @Query("SELECT AVG(o.finalAmount) FROM Order o WHERE o.status = 'COMPLETED'")
    Double getAverageOrderValue();

    // ✅ الطلبات المعلقة منذ فترة طويلة
    @Query("SELECT o FROM Order o WHERE o.status = 'PENDING' AND o.createdAt < :timeout")
    List<Order> findStalePendingOrders(@Param("timeout") LocalDateTime timeout);

    // ✅ تحديث حالة الطلب
    @Modifying
    @Transactional
    @Query("UPDATE Order o SET o.status = :status, o.updatedAt = CURRENT_TIMESTAMP WHERE o.id = :orderId")
    int updateOrderStatus(@Param("orderId") Long orderId, @Param("status") OrderStatus status);

    // ✅ تحديث معلومات الدفع
    @Modifying
    @Transactional
    @Query("UPDATE Order o SET o.transactionId = :transactionId, o.paymentDate = CURRENT_TIMESTAMP, o.status = 'PROCESSING' WHERE o.id = :orderId")
    int updatePaymentInfo(@Param("orderId") Long orderId, @Param("transactionId") String transactionId);

    // ✅ تقرير المبيعات اليومية (باستخدام Batch)
    @Query("SELECT DATE(o.createdAt) as date, COUNT(o), SUM(o.finalAmount) FROM Order o WHERE o.status = 'COMPLETED' AND o.createdAt BETWEEN :startDate AND :endDate GROUP BY DATE(o.createdAt)")
    List<Object[]> getDailySalesReport(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    // ✅ أفضل المنتجات مبيعاً
    @Query("SELECT o.productId, SUM(o.quantity), SUM(o.finalAmount) FROM Order o WHERE o.status = 'COMPLETED' AND o.createdAt BETWEEN :startDate AND :endDate GROUP BY o.productId ORDER BY SUM(o.quantity) DESC")
    List<Object[]> getTopProducts(@Param("startDate") LocalDateTime startDate,
                                  @Param("endDate") LocalDateTime endDate,
                                  Pageable pageable);


}