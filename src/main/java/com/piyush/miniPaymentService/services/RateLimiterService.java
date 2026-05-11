package com.piyush.miniPaymentService.services;

import io.github.bucket4j.Bucket;
import io.github.bucket4j.BucketConfiguration;
import io.github.bucket4j.distributed.proxy.ProxyManager;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class RateLimiterService {
    private static final org.slf4j.Logger logger =
            org.slf4j.LoggerFactory.getLogger(RateLimiterService.class);
    private final ProxyManager<String> proxyManager;
    public RateLimiterService(ProxyManager<String> proxyManager){
        this.proxyManager = proxyManager;
    }

    private BucketConfiguration configFor(String endpoint){
        return switch (endpoint) {
            case "transfer", "debit", "credit" -> BucketConfiguration.builder()
                    .addLimit(limit -> limit.capacity(5).refillGreedy(5, Duration.ofMinutes(1)))
                    .build();

            default -> BucketConfiguration.builder()
                    .addLimit(limit -> limit.capacity(5).refillGreedy(5, Duration.ofMinutes(10)))
                    .build();
        };
    }

    public boolean tryConsume(String userId, String endpoint){
        String key = "rate_limit:" + endpoint + ":" + userId;
        Bucket bucket = proxyManager.getProxy(key, () -> configFor(endpoint));
        boolean consumed = bucket.tryConsume(1);
        logger.info("Rate limit — key: {}, allowed: {}, remaining tokens: {}",
                key, consumed, bucket.getAvailableTokens());
        return consumed;
    }
}
