package com.example.ahmad1234.utils;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class RequestCounter {

    private final Map<String, AtomicInteger> counters = new ConcurrentHashMap<>();
    private final Map<String, Long> resetTimes = new ConcurrentHashMap<>();

    public int incrementAndGet(String key) {
        long now = System.currentTimeMillis();
        long minuteStart = now - (now % 60000);

        if (!resetTimes.containsKey(key) || resetTimes.get(key) != minuteStart) {
            counters.put(key, new AtomicInteger(0));
            resetTimes.put(key, minuteStart);
        }

        return counters.get(key).incrementAndGet();
    }
}
