package com.example.ahmad1234.Service;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LoadBalancerService {

    private final List<String> servers = List.of(
            "Server-A (8081)",
            "Server-B (8082)",
            "Server-C (8083)",
            "Server-D (8084)"
    );

    private final List<Integer> weights = List.of(40, 30, 20, 10);  // وزن كل خادم

    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);

    // استراتيجية Round-Robin
    public String getNextServer() {
        int index = roundRobinCounter.getAndIncrement() % servers.size();
        return servers.get(index);
    }

    // استراتيجية Weighted Round-Robin (خوادم أقوى تأخذ طلبات أكثر)
    public String getWeightedServer() {
        int random = ThreadLocalRandom.current().nextInt(100);
        int cumulativeWeight = 0;

        for (int i = 0; i < servers.size(); i++) {
            cumulativeWeight += weights.get(i);
            if (random < cumulativeWeight) {
                return servers.get(i);
            }
        }
        return servers.get(0);
    }

    // استراتيجية Least Connections (بناءً على معرف المستخدم لتثبيت الجلسة)
    public String getServerByUserId(Long userId) {
        int index = (int) (userId % servers.size());
        return servers.get(index);
    }

    public List<String> getAllServers() {
        return servers;
    }

    public int getServerCount() {
        return servers.size();
    }
}