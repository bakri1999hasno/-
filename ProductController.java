package com.example.ahmad1234.Controller;

import com.example.ahmad1234.Dto.ApiResponse;
import com.example.ahmad1234.Model.Product;
import com.example.ahmad1234.Service.CacheService;
import com.example.ahmad1234.Service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController                           // ✅ يعني هذا الكلاس يستقبل طلبات HTTP
@RequestMapping("/api/products")          // ✅ كل الطلبات تبدأ بـ /api/products
@RequiredArgsConstructor                  // ✅ ينشئ Constructor تلقائياً
@Slf4j                                    // ✅ يسمح باستخدام log.info()
public class ProductController {

    // ===== الخدمات التي سنستخدمها =====
    private final ProductService productService;    // للتعامل مع قاعدة البيانات
    private final CacheService cacheService;        // للتخزين المؤقت (Redis)

    // ================================================================
    // 1. جلب جميع المنتجات (مع Pagination)
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products?page=0&size=20
    // ================================================================
    @GetMapping
    public ResponseEntity<ApiResponse<Page<Product>>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,      // رقم الصفحة (يبدأ من 0)
            @RequestParam(defaultValue = "20") int size) {   // عدد المنتجات في الصفحة

        // استدعاء الخدمة لجلب المنتجات
        Page<Product> products = productService.getAllProducts(PageRequest.of(page, size));

        // إرجاع الرد مع البيانات
        return ResponseEntity.ok(new ApiResponse<>(true, "Products retrieved successfully", products));
    }

    // ================================================================
    // 2. جلب منتج معين حسب ID (مع استخدام Cache)
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products/1
    // ================================================================
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProduct(@PathVariable Long id) {

        // ✅ أولاً: نحاول نجيب المنتج من الـ Cache (Redis)
        // إذا كان موجود، يرجع فوراً بدون لمس قاعدة البيانات
        Product product = cacheService.getProductWithCache(id);

        // إذا لم يوجد المنتج
        if (product == null) {
            return ResponseEntity.ok(new ApiResponse<>(false, "Product not found", null));
        }

        return ResponseEntity.ok(new ApiResponse<>(true, "Product retrieved successfully", product));
    }

    // ================================================================
    // 3. جلب المنتجات المتاحة فقط
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products/available
    // ================================================================
    @GetMapping("/available")
    public ResponseEntity<ApiResponse<List<Product>>> getAvailableProducts() {

        List<Product> products = productService.getAvailableProducts();

        return ResponseEntity.ok(new ApiResponse<>(true, "Available products retrieved", products));
    }

    // ================================================================
    // 4. جلب المنتجات حسب الفئة
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products/category/Electronics
    // ================================================================
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByCategory(@PathVariable String category) {

        List<Product> products = productService.getProductsByCategory(category);

        return ResponseEntity.ok(new ApiResponse<>(true, "Products by category retrieved", products));
    }

    // ================================================================
    // 5. جلب المنتجات الأكثر مبيعاً
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products/top-selling?page=0&size=10
    // ================================================================
    @GetMapping("/top-selling")
    public ResponseEntity<ApiResponse<Page<Product>>> getTopSellingProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Product> products = productService.getTopSellingProducts(PageRequest.of(page, size));

        return ResponseEntity.ok(new ApiResponse<>(true, "Top selling products retrieved", products));
    }

    // ================================================================
    // 6. جلب المنتجات ذات المخزون المنخفض (للمدير فقط)
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products/low-stock?threshold=10
    // ================================================================
    @GetMapping("/low-stock")
    public ResponseEntity<ApiResponse<List<Product>>> getLowStockProducts(
            @RequestParam(defaultValue = "10") int threshold) {

        List<Product> products = productService.getLowStockProducts(threshold);

        return ResponseEntity.ok(new ApiResponse<>(true, "Low stock products retrieved", products));
    }

    // ================================================================
    // 7. إضافة منتج جديد (Admin only)
    // ================================================================
    // 🌐 POST http://localhost:8081/api/products
    // Body: { "name": "新产品", "price": 100, "stock": 50, ... }
    // ================================================================
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody Product product) {

        Product savedProduct = productService.createProduct(product);

        return ResponseEntity.ok(new ApiResponse<>(true, "Product created successfully", savedProduct));
    }

    // ================================================================
    // 8. تحديث منتج موجود
    // ================================================================
    // 🌐 PUT http://localhost:8081/api/products/1
    // Body: { "name": "اسم جديد", "price": 150 }
    // ================================================================
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id,
            @RequestBody Product product) {

        Product updatedProduct = productService.updateProduct(id, product);

        if (updatedProduct == null) {
            return ResponseEntity.ok(new ApiResponse<>(false, "Product not found", null));
        }

        // ✅ مهم: بعد تحديث المنتج، نحذفه من الـ Cache عشان يصير محدث
        cacheService.evictProductCache(id);

        return ResponseEntity.ok(new ApiResponse<>(true, "Product updated successfully", updatedProduct));
    }

    // ================================================================
    // 9. حذف منتج
    // ================================================================
    // 🌐 DELETE http://localhost:8081/api/products/1
    // ================================================================
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteProduct(@PathVariable Long id) {

        boolean deleted = productService.deleteProduct(id);

        if (!deleted) {
            return ResponseEntity.ok(new ApiResponse<>(false, "Product not found", null));
        }

        // ✅ حذف المنتج من الـ Cache
        cacheService.evictProductCache(id);

        return ResponseEntity.ok(new ApiResponse<>(true, "Product deleted successfully", null));
    }

    // ================================================================
    // 10. البحث عن المنتجات (مع فلتر متقدم)
    // ================================================================
    // 🌐 GET http://localhost:8081/api/products/search?name=laptop&category=Electronics&minPrice=1000&maxPrice=5000
    // ================================================================
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<Product>>> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Page<Product> products = productService.searchProducts(
                name, category, minPrice, maxPrice, PageRequest.of(page, size)
        );

        return ResponseEntity.ok(new ApiResponse<>(true, "Search results", products));
    }
}