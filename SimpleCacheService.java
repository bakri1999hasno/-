package com.example.ahmad1234.Service;

import com.example.ahmad1234.Model.Product;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SimpleCacheService {

    private final Map<Long, Product> cache = new ConcurrentHashMap<>();

    public Product getProduct(Long id) {
        return cache.get(id);
    }

    public void putProduct(Long id, Product product) {
        cache.put(id, product);
    }

}
