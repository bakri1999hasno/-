package com.example.ahmad1234.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

@Aspect
@Component
@Slf4j
public class PerformanceAspect {

    @Around("@annotation(org.springframework.web.bind.annotation.PostMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.GetMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.PutMapping) || " +
            "@annotation(org.springframework.web.bind.annotation.DeleteMapping)")
    public Object measurePerformance(ProceedingJoinPoint joinPoint) throws Throwable {
        Instant start = Instant.now();
        String methodName = joinPoint.getSignature().toShortString();

        try {
            return joinPoint.proceed();
        } finally {
            Instant end = Instant.now();
            long duration = Duration.between(start, end).toMillis();

            if (duration > 1000) {
                log.warn("⚠️ SLOW API - {} executed in {} ms", methodName, duration);
            } else if (duration > 500) {
                log.info("API {} executed in {} ms", methodName, duration);
            } else {
                log.debug("API {} executed in {} ms", methodName, duration);
            }
        }
    }
}
