package com.example.ahmad1234.Service;

import com.example.ahmad1234.Model.Product;
import com.example.ahmad1234.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheService {

    private final ProductRepository productRepository;

    @Cacheable(value = "products", key = "#id")
    public Product getProductWithCache(Long id) {
        log.info("Cache MISS for product {}", id);

        // محاكاة تأخير قاعدة البيانات
        try { Thread.sleep(50); } catch (InterruptedException e) {}

        return productRepository.findById(id).orElse(null);
    }

    @CacheEvict(value = "products", key = "#id")
    public void evictProductCache(Long id) {
        log.info("Cache EVICTED for product {}", id);
    }

    @CacheEvict(value = "products", allEntries = true)
    public void clearAllCache() {
        log.info("All product cache cleared");
    }
}
