package com.example.ahmad1234.Service;

import com.example.ahmad1234.Model.Invoice;
import com.example.ahmad1234.Model.Notification;
import com.example.ahmad1234.Model.Order;
import com.example.ahmad1234.Repository.InvoiceRepository;
import com.example.ahmad1234.Repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AsyncNotificationService {

    private final InvoiceRepository invoiceRepository;
    private final NotificationRepository notificationRepository;

    @Async("taskExecutor")
    public void generateInvoiceAsync(Order order) {
        try {
            log.info("Generating invoice asynchronously for order: {}", order.getId());

            // محاكاة وقت المعالجة
            Thread.sleep(100);

            Invoice invoice = new Invoice();
            invoice.setInvoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            invoice.setOrderId(order.getId());
            invoice.setUserId(order.getUserId());
            invoice.setSubtotal(order.getTotalAmount());
            invoice.setTaxAmount(order.getTotalAmount() * 0.15);
            invoice.setFinalAmount(order.getTotalAmount() * 1.15);
            invoice.setStatus(Invoice.InvoiceStatus.GENERATED);
            invoice.setGeneratedAt(LocalDateTime.now());

            invoiceRepository.save(invoice);
            log.info("Invoice generated for order {}: {}", order.getId(), invoice.getInvoiceNumber());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Invoice generation interrupted for order {}", order.getId());
        } catch (Exception e) {
            log.error("Failed to generate invoice for order {}: {}", order.getId(), e.getMessage());
        }
    }

    @Async("taskExecutor")
    public void sendNotificationAsync(Order order) {
        try {
            log.info("Sending notification asynchronously for order: {}", order.getId());

            // محاكاة وقت المعالجة
            Thread.sleep(50);

            Notification notification = new Notification();
            notification.setUserId(order.getUserId());
            notification.setTitle("Order Confirmation");
            notification.setMessage("Your order #" + order.getId() + " has been confirmed!");
            notification.setBody("Total amount: " + order.getTotalAmount() + " SAR");
            notification.setType(Notification.NotificationType.EMAIL);
            notification.setPriority(Notification.NotificationPriority.NORMAL);
            notification.setIsSent(true);
            notification.setSentAt(LocalDateTime.now());

            notificationRepository.save(notification);
            log.info("Notification sent for order {}", order.getId());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Notification sending interrupted for order {}", order.getId());
        } catch (Exception e) {
            log.error("Failed to send notification for order {}: {}", order.getId(), e.getMessage());
        }
    }
}
