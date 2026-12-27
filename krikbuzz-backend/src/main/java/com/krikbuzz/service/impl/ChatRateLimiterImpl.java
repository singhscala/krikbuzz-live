package com.krikbuzz.service.impl;

import com.krikbuzz.service.ChatRateLimiter;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatRateLimiterImpl implements ChatRateLimiter {

    private static final int MAX_MESSAGES = 5;
    private static final long WINDOW_MILLIS = 10_000;

    private final ConcurrentHashMap<Long, Deque<Long>> userMessages =
            new ConcurrentHashMap<>();

    @Override
    public boolean allowMessage(Long userId) {

        long now = System.currentTimeMillis();

        Deque<Long> timestamps = userMessages.computeIfAbsent(
                userId, key -> new ArrayDeque<>()
        );

        synchronized (timestamps) {

            while (!timestamps.isEmpty()
                    && now - timestamps.peekFirst() >= WINDOW_MILLIS) {
                timestamps.pollFirst();
            }

            if (timestamps.size() >= MAX_MESSAGES) {
                return false;
            }

            timestamps.addLast(now);
            return true;
        }
    }
}