package com.example.ahmad1234.Service;

import com.example.ahmad1234.Dto.OrderRequest;
import com.example.ahmad1234.exception.BusinessException;
import com.example.ahmad1234.Model.Order;
import com.example.ahmad1234.Model.Order.OrderStatus;
import com.example.ahmad1234.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final InventoryService inventoryService;
    private final WalletService walletService;
    private final OrderRepository orderRepository;
    private final AsyncNotificationService asyncNotificationService;
    private final LoadBalancerService loadBalancerService;
    private final CacheService cacheService;

    @Value("${parallel.max-concurrent-requests:50}")
    private int maxConcurrentRequests;

    private int currentRequests = 0;

    @Transactional(rollbackFor = Exception.class)
    public Order placeOrder(Long userId, OrderRequest request) {

        // 1. التحكم في الموارد
        synchronized (this) {
            if (currentRequests >= maxConcurrentRequests) {
                throw new BusinessException("System is busy. Please try again later.");
            }
            currentRequests++;
        }

        try {
            Long productId = request.getProductId();
            int quantity = request.getQuantity();
            Double productPrice = request.getProductPrice();
            Double totalAmount = productPrice * quantity;

            log.info("Placing order: userId={}, productId={}, quantity={}", userId, productId, quantity);

            // 2. الخصم من المحفظة
            boolean walletDeducted = walletService.deductBalance(userId, totalAmount);
            if (!walletDeducted) {
                throw new BusinessException("Insufficient wallet balance");
            }

            // 3. تقليل المخزون (مع قفل متفائل)
            boolean stockReduced = inventoryService.reduceStock(productId, quantity);
            if (!stockReduced) {
                // إعادة المبلغ إلى المحفظة
                walletService.addBalance(userId, totalAmount);
                throw new BusinessException("Insufficient stock");
            }

            // 4. إنشاء الطلب
            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setUnitPrice(productPrice);
            order.setTotalAmount(totalAmount);
            order.setFinalAmount(totalAmount);
            order.setStatus(OrderStatus.COMPLETED);
            order.setCreatedAt(LocalDateTime.now());
            order.setAssignedServer(loadBalancerService.getNextServer());

            Order savedOrder = orderRepository.save(order);

            // 5. معالجة غير متزامنة
            asyncNotificationService.generateInvoiceAsync(savedOrder);
            asyncNotificationService.sendNotificationAsync(savedOrder);

            // 6. إزالة المنتج من cache
            cacheService.evictProductCache(productId);

            log.info("Order {} placed successfully on {}", savedOrder.getId(), savedOrder.getAssignedServer());
            return savedOrder;

        } finally {
            synchronized (this) {
                currentRequests--;
            }
        }
    }

    public Page<Order> getUserOrders(Long userId, int page, int size) {
        return orderRepository.findByUserId(userId, PageRequest.of(page, size));
    }
}
