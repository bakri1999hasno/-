package com.example.ahmad1234.Controller;

import com.example.ahmad1234.Dto.ApiResponse;
import com.example.ahmad1234.Service.BatchProcessingService;
import com.example.ahmad1234.Service.CacheService;
import com.example.ahmad1234.Service.LoadBalancerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final BatchProcessingService batchProcessingService;
    private final CacheService cacheService;
    private final LoadBalancerService loadBalancerService;

    @PostMapping("/batch/process-sales")
    public ResponseEntity<ApiResponse<?>> processDailySales() {
        batchProcessingService.processDailySalesBatch();
        return ResponseEntity.ok(new ApiResponse<>(true, "Batch processing started", null));
    }

    @DeleteMapping("/cache/clear")
    public ResponseEntity<ApiResponse<?>> clearCache() {
        cacheService.clearAllCache();
        return ResponseEntity.ok(new ApiResponse<>(true, "Cache cleared successfully", null));
    }

    @GetMapping("/load-balancer/status")
    public ResponseEntity<ApiResponse<?>> getLoadBalancerStatus() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Load balancer status", Map.of(
                "servers", loadBalancerService.getAllServers(),
                "serverCount", loadBalancerService.getServerCount(),
                "nextServer", loadBalancerService.getNextServer()
        )));
    }
}
