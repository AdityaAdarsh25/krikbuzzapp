package com.example.AIOpen.Krikbuzz.chat.service;


import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatRateLimiter {
    private static final int MAX_MESSAGES = 5;
    private static final Duration WINDOW = Duration.ofSeconds(10);
    private final Map<Long, Deque<Instant>> hits = new ConcurrentHashMap<>();
    public boolean tryAcquire(Long userId) {
        Deque<Instant> q = hits.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (q) {
            Instant now = Instant.now();
            while (!q.isEmpty() && q.peekFirst().isBefore(now.minus(WINDOW))) {
                q.pollFirst();
            }
            if (q.size() > MAX_MESSAGES) return false;
            q.addLast(now);
            return true;

        }
    }
}
