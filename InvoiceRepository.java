package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.Invoice;
import com.example.ahmad1234.Model.Invoice.InvoiceStatus;
import org.springframework.data.domain.Page;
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
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    // ========== 1. الدوال الأساسية ==========

    Optional<Invoice> findByOrderId(Long orderId);

    Optional<Invoice> findByInvoiceNumber(String invoiceNumber);

    List<Invoice> findByUserId(Long userId);

    Page<Invoice> findByUserId(Long userId, Pageable pageable);

    List<Invoice> findByStatus(InvoiceStatus status);

    Page<Invoice> findByStatus(InvoiceStatus status, Pageable pageable);

    // ========== 2. الدوال حسب التواريخ ==========

    @Query("SELECT i FROM Invoice i WHERE i.createdAt BETWEEN :startDate AND :endDate")
    List<Invoice> findInvoicesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT i FROM Invoice i WHERE i.createdAt BETWEEN :startDate AND :endDate")
    Page<Invoice> findInvoicesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate,
                                           Pageable pageable);

    @Query("SELECT i FROM Invoice i WHERE i.sentAt BETWEEN :startDate AND :endDate")
    List<Invoice> findInvoicesSentBetweenDates(@Param("startDate") LocalDateTime startDate,
                                               @Param("endDate") LocalDateTime endDate);

    // ========== 3. الدوال للحالات المختلفة ==========

    List<Invoice> findByStatusAndCreatedAtBefore(InvoiceStatus status, LocalDateTime date);

    @Query("SELECT i FROM Invoice i WHERE i.status = 'PENDING' AND i.createdAt < :timeout")
    List<Invoice> findStalePendingInvoices(@Param("timeout") LocalDateTime timeout);

    // ========== 4. دوال التحديث ==========

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.status = 'SENT', i.sentAt = CURRENT_TIMESTAMP WHERE i.id = :id")
    int markAsSent(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.status = 'PAID', i.paidAt = CURRENT_TIMESTAMP WHERE i.id = :id")
    int markAsPaid(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.status = 'CANCELLED' WHERE i.id = :id")
    int cancelInvoice(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.status = 'OVERDUE' WHERE i.id = :id")
    int markAsOverdue(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.retryCount = i.retryCount + 1, i.errorMessage = :errorMessage WHERE i.id = :id")
    int incrementRetryCount(@Param("id") Long id, @Param("errorMessage") String errorMessage);

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.pdfUrl = :pdfUrl WHERE i.id = :id")
    int updatePdfUrl(@Param("id") Long id, @Param("pdfUrl") String pdfUrl);

    @Modifying
    @Transactional
    @Query("UPDATE Invoice i SET i.qrCodeUrl = :qrCodeUrl, i.qrCodeData = :qrCodeData WHERE i.id = :id")
    int updateQrCode(@Param("id") Long id,
                     @Param("qrCodeUrl") String qrCodeUrl,
                     @Param("qrCodeData") String qrCodeData);

    // ========== 5. الإحصائيات ==========

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.status = 'PENDING'")
    long countPendingInvoices();

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate")
    long countPaidInvoicesBetweenDates(@Param("startDate") LocalDateTime startDate,
                                       @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(i.finalAmount), 0) FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate")
    Double getTotalPaidAmountBetweenDates(@Param("startDate") LocalDateTime startDate,
                                          @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(i.subtotal), 0) FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate")
    Double getTotalSubtotalBetweenDates(@Param("startDate") LocalDateTime startDate,
                                        @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(i.taxAmount), 0) FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate")
    Double getTotalTaxAmountBetweenDates(@Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT COALESCE(SUM(i.discountAmount), 0) FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate")
    Double getTotalDiscountAmountBetweenDates(@Param("startDate") LocalDateTime startDate,
                                              @Param("endDate") LocalDateTime endDate);

    // ========== 6. الإحصائيات حسب المستخدم ==========

    @Query("SELECT COALESCE(SUM(i.finalAmount), 0) FROM Invoice i WHERE i.userId = :userId AND i.status = 'PAID'")
    Double getTotalSpentByUser(@Param("userId") Long userId);

    @Query("SELECT COUNT(i) FROM Invoice i WHERE i.userId = :userId AND i.status = 'PAID'")
    long getInvoiceCountByUser(@Param("userId") Long userId);

    @Query("SELECT i FROM Invoice i WHERE i.userId = :userId ORDER BY i.createdAt DESC")
    List<Invoice> findLatestInvoicesByUser(@Param("userId") Long userId, Pageable pageable);

    // ========== 7. التقارير المجمعة ==========

    @Query("SELECT FUNCTION('DATE', i.paidAt) as date, COUNT(i), SUM(i.finalAmount) " +
            "FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('DATE', i.paidAt) ORDER BY FUNCTION('DATE', i.paidAt)")
    List<Object[]> getDailyInvoiceReport(@Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT i.paymentMethod, COUNT(i), SUM(i.finalAmount) " +
            "FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate " +
            "GROUP BY i.paymentMethod")
    List<Object[]> getPaymentMethodStats(@Param("startDate") LocalDateTime startDate,
                                         @Param("endDate") LocalDateTime endDate);

    @Query("SELECT FUNCTION('MONTH', i.paidAt) as month, COUNT(i), SUM(i.finalAmount) " +
            "FROM Invoice i WHERE i.status = 'PAID' AND i.paidAt BETWEEN :startDate AND :endDate " +
            "GROUP BY FUNCTION('MONTH', i.paidAt)")
    List<Object[]> getMonthlyInvoiceReport(@Param("startDate") LocalDateTime startDate,
                                           @Param("endDate") LocalDateTime endDate);

    // ========== 8. البحث المتقدم ==========

    @Query("SELECT i FROM Invoice i WHERE " +
            "(:userId IS NULL OR i.userId = :userId) AND " +
            "(:status IS NULL OR i.status = :status) AND " +
            "(:invoiceNumber IS NULL OR i.invoiceNumber LIKE CONCAT('%', :invoiceNumber, '%')) AND " +
            "(:startDate IS NULL OR i.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR i.createdAt <= :endDate)")
    Page<Invoice> searchInvoices(@Param("userId") Long userId,
                                 @Param("status") InvoiceStatus status,
                                 @Param("invoiceNumber") String invoiceNumber,
                                 @Param("startDate") LocalDateTime startDate,
                                 @Param("endDate") LocalDateTime endDate,
                                 Pageable pageable);

    // ========== 9. دوال التحقق ==========

    boolean existsByOrderId(Long orderId);

    boolean existsByInvoiceNumber(String invoiceNumber);

    @Query("SELECT CASE WHEN COUNT(i) > 0 THEN true ELSE false END FROM Invoice i WHERE i.orderId = :orderId AND i.status = 'PAID'")
    boolean isOrderInvoicePaid(@Param("orderId") Long orderId);
}