package com.zy.hmrc.v1.service;

import org.springframework.stereotype.Service;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// In production, use Redis or a database instead of in-memory map
@Service
public class AuthorizationStateStore {

    // state -> { "userId": "...", "code_verifier": "..." }
    private final Map<String, StateData> stateStore = new ConcurrentHashMap<>();

    public void save(String state, String userId, String codeVerifier, Duration ttl) {
        stateStore.put(state, new StateData(userId, codeVerifier));
        // Simple TTL simulation (not production-grade)
        new Thread(() -> {
            try {
                Thread.sleep(ttl.toMillis());
                stateStore.remove(state);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public StateData getAndRemove(String state) {
        return stateStore.remove(state);
    }

    public record StateData(String userId, String codeVerifier) {}
}
