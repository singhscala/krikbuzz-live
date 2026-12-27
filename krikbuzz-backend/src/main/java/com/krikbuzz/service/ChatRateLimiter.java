package com.krikbuzz.service;

public interface ChatRateLimiter {

    boolean allowMessage(Long userId);
}