package com.example.ahmad1234.Service;

import com.example.ahmad1234.exception.BusinessException;
import com.example.ahmad1234.Model.Product;
import com.example.ahmad1234.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductService {

    private final ProductRepository productRepository;

    // ✅ جلب جميع المنتجات مع Pagination
    public Page<Product> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    // ✅ جلب منتج حسب ID
    public Product getProduct(Long id) {
        return productRepository.findById(id).orElse(null);
    }
    // ========== 3. جلب المنتجات المتاحة (بدون باراميترات) ==========
    // ✅ هذه الدالة تستخدم في الـ Controller مباشرة
    public List<Product> getAvailableProducts() {
        return productRepository.findAvailableProducts();
    }

    // ✅ جلب المنتجات المتاحة
    public Page<Product> getAvailableProducts(Pageable pageable) {
        return productRepository.findByIsAvailableTrue(pageable);
    }

    // ✅ جلب المنتجات حسب الفئة
    public List<Product> getProductsByCategory(String category) {
        return productRepository.findByCategory(category);
    }

    // ✅ جلب المنتجات الأكثر مبيعاً
    public Page<Product> getTopSellingProducts(Pageable pageable) {
        return productRepository.findTopSellingProducts(pageable);
    }

    // ✅ جلب المنتجات ذات المخزون المنخفض
    public List<Product> getLowStockProducts(int threshold) {
        return productRepository.findLowStockProducts(threshold);
    }

    // ✅ إضافة منتج جديد
    @Transactional
    public Product createProduct(Product product) {
        if (product.getName() == null || product.getName().isEmpty()) {
            throw new BusinessException("Product name is required");
        }

        product.setVersion(0);
        product.setSalesCount(0);
        product.setRating(0.0);
        product.setReviewCount(0);

        log.info("Creating new product: {}", product.getName());
        return productRepository.save(product);
    }

    // ✅ تحديث منتج
    @Transactional
    public Product updateProduct(Long id, Product product) {
        Product existingProduct = productRepository.findById(id).orElse(null);

        if (existingProduct == null) {
            log.warn("Product not found for update: {}", id);
            return null;
        }

        // تحديث الحقول
        if (product.getName() != null) existingProduct.setName(product.getName());
        if (product.getDescription() != null) existingProduct.setDescription(product.getDescription());
        if (product.getPrice() != null) existingProduct.setPrice(product.getPrice());
        if (product.getStock() != null) existingProduct.setStock(product.getStock());
        if (product.getCategory() != null) existingProduct.setCategory(product.getCategory());
        if (product.getImageUrl() != null) existingProduct.setImageUrl(product.getImageUrl());
        if (product.getIsAvailable() != null) existingProduct.setIsAvailable(product.getIsAvailable());

        log.info("Updating product: {}", id);
        return productRepository.save(existingProduct);
    }

    // ✅ حذف منتج
    @Transactional
    public boolean deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            return false;
        }

        productRepository.deleteById(id);
        log.info("Deleting product: {}", id);
        return true;
    }

    // ✅ البحث عن المنتجات
    public Page<Product> searchProducts(String name, String category, Double minPrice, Double maxPrice, Pageable pageable) {
        return productRepository.searchProducts(name, category, minPrice, maxPrice, pageable);
    }

    // ✅ تحديث المخزون (للإستخدام الداخلي)
    @Transactional
    public boolean updateStock(Long productId, int quantity, boolean isDecrease) {
        if (isDecrease) {
            int updated = productRepository.decreaseStock(productId, quantity);
            return updated > 0;
        } else {
            int updated = productRepository.increaseStock(productId, quantity);
            return updated > 0;
        }
    }

    // ✅ التحقق من وجود منتج
    public boolean productExists(Long id) {
        return productRepository.existsById(id);
    }
}