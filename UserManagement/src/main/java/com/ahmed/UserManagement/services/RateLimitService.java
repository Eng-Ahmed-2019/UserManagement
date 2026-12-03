package com.ahmed.UserManagement.services;

import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class RateLimitService {

    private static class Bucket {
        private long windowStart;
        private int count;

        public Bucket(long windowStart) {
            this.windowStart = windowStart;
            this.count = 0;
        }
    }

    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    private static final int MAX_REQUESTS = 5;

    private static final long WINDOW_MILLIS = 60_000;

    public boolean allowRequest(String key) {

        long now = System.currentTimeMillis();

        Bucket bucket = buckets.computeIfAbsent(
                key,
                k -> new Bucket(now));

        // Multi-Tasking
        synchronized (bucket) {
            if (now - bucket.windowStart >= WINDOW_MILLIS) {
                bucket.windowStart = now;
                bucket.count = 0;
            }

            if (bucket.count >= MAX_REQUESTS) {
                return false;
            }

            bucket.count++;

            return true;
        }
    }
}