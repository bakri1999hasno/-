package com.example.ahmad1234.Service;

import com.example.ahmad1234.Model.Product;
import com.example.ahmad1234.Repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final ProductRepository productRepository;

    @Transactional
    @Retryable(value = ObjectOptimisticLockingFailureException.class, maxAttempts = 3)
    public boolean reduceStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        log.debug("Reducing stock for product {}: current stock={}, requested={}",
                productId, product.getStock(), quantity);

        if (product.getStock() < quantity) {
            log.warn("Insufficient stock for product {}: available={}, requested={}",
                    productId, product.getStock(), quantity);
            return false;
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        log.info("Stock reduced for product {}: new stock={}", productId, product.getStock());
        return true;
    }

    @Transactional
    public boolean increaseStock(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setStock(product.getStock() + quantity);
        productRepository.save(product);
        return true;
    }

    public int getStock(Long productId) {
        return productRepository.findById(productId)
                .map(Product::getStock)
                .orElse(0);
    }
}
