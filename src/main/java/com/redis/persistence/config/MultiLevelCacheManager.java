package com.redis.persistence.config;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.Callable;

public class MultiLevelCacheManager implements CacheManager {

    private final CacheManager caffeineCacheManager;
    private final CacheManager redisCacheManager;

    public MultiLevelCacheManager(CacheManager caffeineCacheManager, CacheManager redisCacheManager) {
        this.caffeineCacheManager = caffeineCacheManager;
        this.redisCacheManager = redisCacheManager;
    }

    @Override
    public Cache getCache(String name) {
        Cache caffeineCache = caffeineCacheManager.getCache(name);
        Cache redisCache = redisCacheManager.getCache(name);

        return new Cache() {
            @Override
            public String getName() {
                return name;
            }

            @Override
            public Object getNativeCache() {
                return this;
            }

            @Override
            public ValueWrapper get(Object key) {
                ValueWrapper value = caffeineCache.get(key);
                if (value != null) {
                    return value;
                }
                value = redisCache.get(key);
                if (value != null) {
                    caffeineCache.put(key, value.get());
                }
                return value;
            }

            @Override
            public <T> T get(Object key, Class<T> type) {
                ValueWrapper value = get(key);
                return value != null ? (T) value.get() : null;
            }

            @Override
            public <T> T get(Object key, Callable<T> valueLoader) {
                throw new UnsupportedOperationException("Not supported");
            }

            @Override
            public void put(Object key, Object value) {
                caffeineCache.put(key, value);
                redisCache.put(key, value);
            }

            @Override
            public void evict(Object key) {
                caffeineCache.evict(key);
                redisCache.evict(key);
            }

            @Override
            public void clear() {
                caffeineCache.clear();
                redisCache.clear();
            }
        };
    }

    @Override
    public Collection<String> getCacheNames() {
        return Collections.singleton("products");
    }
}
