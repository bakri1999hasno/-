package com.example.ahmad1234.Service;

import com.example.ahmad1234.Model.Order;
import com.example.ahmad1234.Repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class BatchProcessingService {

    private final OrderRepository orderRepository;

    @Value("${parallel.batch-size:100}")
    private int batchSize;

    @Scheduled(cron = "0 0 2 * * ?")  // كل يوم الساعة 2 صباحاً
    public void processDailySalesBatch() {
        log.info("Starting daily sales batch processing at {}", LocalDateTime.now());

        LocalDateTime startOfYesterday = LocalDateTime.now().minusDays(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfYesterday = LocalDateTime.now().minusDays(1).withHour(23).withMinute(59).withSecond(59);

        int pageNumber = 0;
        List<Order> batch;
        double totalSales = 0;
        int totalOrders = 0;

        long startTime = System.currentTimeMillis();

        do {
            batch = orderRepository.findOrdersBetweenDates(startOfYesterday, endOfYesterday,
                    PageRequest.of(pageNumber, batchSize));

            if (!batch.isEmpty()) {
                double batchTotal = batch.stream().mapToDouble(Order::getTotalAmount).sum();
                totalSales += batchTotal;
                totalOrders += batch.size();

                log.info("Processed batch {}: {} orders, total sales: {:.2f} SAR",
                        pageNumber + 1, batch.size(), batchTotal);
            }

            pageNumber++;
        } while (batch.size() == batchSize);

        long processingTime = System.currentTimeMillis() - startTime;

        log.info("Daily sales batch processing completed in {} ms", processingTime);
        log.info("Summary: {} orders processed, total sales: {:.2f} SAR", totalOrders, totalSales);
    }
}
