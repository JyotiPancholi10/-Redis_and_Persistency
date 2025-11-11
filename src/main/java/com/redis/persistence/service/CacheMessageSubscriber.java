package com.redis.persistence.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CacheMessageSubscriber implements MessageListener {

    private final List<CacheManager> cacheManagers; // both caffeine + redis managers
//    private final CacheManager cacheManager;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String msg = new String(message.getBody());
        log.info("Received cache message -> {}", msg);

        try {
            if (msg.startsWith("invalidate:")) {
                String payload = msg.substring("invalidate:".length());
                // payload either "cacheName:key" or "cacheName"
                if (payload.contains(":")) {
                    String[] parts = payload.split(":", 2);
                    String cacheName = parts[0];
                    String key = parts[1];
                    for (CacheManager cm : cacheManagers) {
                        try {
                            var cache = cm.getCache(cacheName);
                            if (cache != null) {
                                cache.evictIfPresent(convertKey(key));
                                log.info("Evicted key {} from {} via {}", key, cacheName, cm.getClass().getSimpleName());
                            }
                        } catch (Exception e) {
                            log.warn("Eviction failed on {}: {}", cm.getClass().getSimpleName(), e.getMessage());
                        }
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Error processing cache message", ex);
        }
    }

    private Object convertKey(String key) {
        // the key could be numeric id or other string
        try {
            return Long.valueOf(key);
        } catch (NumberFormatException ex) {
            return key;
        }
    }
}

