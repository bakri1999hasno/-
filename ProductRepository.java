package com.example.ahmad1234.Repository;

import com.example.ahmad1234.Model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByName(String name);

    List<Product> findByCategory(String category);

    // ✅ الدالة المطلوبة: تجلب المنتجات المتاحة
    @Query("SELECT p FROM Product p WHERE p.isAvailable = true")
    List<Product> findAvailableProducts();

    // ✅ نفس الدالة ولكن مع Pagination
    @Query("SELECT p FROM Product p WHERE p.isAvailable = true")
    Page<Product> findAvailableProducts(Pageable pageable);

    // ✅ طريقة أخرى (تعمل في بعض إصدارات Spring)
    List<Product> findByIsAvailableTrue();

    Page<Product> findByIsAvailableTrue(Pageable pageable);

    // ✅ المنتجات الأكثر مبيعاً (مع Pagination)
    @Query("SELECT p FROM Product p ORDER BY p.salesCount DESC")
    Page<Product> findTopSellingProducts(Pageable pageable);

    // ✅ المنتجات ذات المخزون المنخفض
    @Query("SELECT p FROM Product p WHERE p.stock < :threshold AND p.isAvailable = true")
    List<Product> findLowStockProducts(@Param("threshold") int threshold);

    // ✅ تحديث المخزون (مع قفل متفائل - تستخدم @Version تلقائياً)
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.stock = p.stock - :quantity, p.salesCount = p.salesCount + :quantity, p.lastSoldAt = CURRENT_TIMESTAMP WHERE p.id = :productId AND p.stock >= :quantity")
    int decreaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    // ✅ زيادة المخزون
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.stock = p.stock + :quantity WHERE p.id = :productId")
    int increaseStock(@Param("productId") Long productId, @Param("quantity") int quantity);

    // ✅ تحديث التقييم
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.rating = (p.rating * p.reviewCount + :newRating) / (p.reviewCount + 1), p.reviewCount = p.reviewCount + 1 WHERE p.id = :productId")
    int updateRating(@Param("productId") Long productId, @Param("newRating") Double newRating);

    // ✅ المنتجات التي تحتاج إعادة تخزين
    @Query("SELECT p FROM Product p WHERE p.stock < p.salesCount * 0.1 AND p.isAvailable = true")
    List<Product> findProductsNeedingRestock();

    // ✅ البحث المتقدم
    @Query("SELECT p FROM Product p WHERE " +
            "(:name IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:category IS NULL OR p.category = :category) AND " +
            "(:minPrice IS NULL OR p.price >= :minPrice) AND " +
            "(:maxPrice IS NULL OR p.price <= :maxPrice)")
    Page<Product> searchProducts(@Param("name") String name,
                                 @Param("category") String category,
                                 @Param("minPrice") Double minPrice,
                                 @Param("maxPrice") Double maxPrice,
                                 Pageable pageable);

}