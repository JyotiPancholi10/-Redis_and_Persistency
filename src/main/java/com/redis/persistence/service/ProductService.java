package com.redis.persistence.service;


import com.redis.persistence.entity.Product;
import com.redis.persistence.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "products")
public class ProductService {

    private final ProductRepository repo;
    private final CacheMessagePublisher publisher;

    // CREATE: store to DB and put into cache (L1+L2 via cache managers)
    @Transactional
    @CachePut(key = "#result.id")
    public Product create(Product p) {
        Product saved = repo.save(p);
        // publish per-key invalidation for other instances
        publisher.publishInvalidation("invalidate:products:" + saved.getId());
        return saved;
    }

    // READ: cache-aside — check cache first, if miss loads from DB
    @Cacheable(key = "#id")
    public Product getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    // UPDATE: update DB and update cache for local instance; publish invalidation for others
    @Transactional
    @CachePut(key = "#p.id")
    public Product update(Product p) {
        Product saved = repo.save(p);
        publisher.publishInvalidation("invalidate:products:" + saved.getId());
        return saved;
    }

    // DELETE: delete DB, evict from local cache and publish invalidation
    @Transactional
    @CacheEvict(key = "#id")
    public void delete(Long id) {
        repo.deleteById(id);
        publisher.publishInvalidation("invalidate:products:" + id);
    }
}

