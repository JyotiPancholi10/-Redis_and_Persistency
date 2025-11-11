package com.redis.persistence.service;


import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.listener.ChannelTopic;

@Service
@RequiredArgsConstructor
public class CacheMessagePublisher {

    private final RedisTemplate<String, String> redisTemplate;
    private final ChannelTopic topic;

    /**
     * Publish a message. Convention:
     * - invalidate:<cacheName>:<key>  -> evict specific key
     * - invalidate:<cacheName>       -> evict entire cache
     */
    public void publishInvalidation(String message) {
        redisTemplate.convertAndSend(topic.getTopic(), message);
    }
}

