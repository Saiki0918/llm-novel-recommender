package com.novel.recommendation.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.novel.recommendation.entity.Novel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Service
public class SemanticCacheService {
    
    private static final Logger log = LoggerFactory.getLogger(SemanticCacheService.class);
    private static final String CACHE_KEY_PREFIX = "semantic:recommendation:";
    private static final long CACHE_TTL_MINUTES = 28800;
    private static final long CACHE_TTL_MS = CACHE_TTL_MINUTES * 60 * 1000;
    
    // 内存缓存作为降级方案
    private final Map<Long, CachedRecommendation> memoryCache = new ConcurrentHashMap<>();
    
    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private static class CachedRecommendation {
        long timestamp;
        List<Novel> novels;
        Map<Long, String> reasons;
        
        CachedRecommendation(List<Novel> novels, Map<Long, String> reasons) {
            this.timestamp = System.currentTimeMillis();
            this.novels = novels;
            this.reasons = reasons;
        }
        
        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > CACHE_TTL_MS;
        }
    }
    
    public Map<String, Object> getCachedRecommendationWithReasons(Long userId) {
        // 先尝试从 Redis 获取
        if (redisTemplate != null) {
            try {
                String key = CACHE_KEY_PREFIX + userId;
                Object cached = redisTemplate.opsForValue().get(key);
                if (cached != null) {
                    String json = cached.toString();
                    @SuppressWarnings("unchecked")
                    Map<String, Object> data = objectMapper.readValue(json, Map.class);
                    return data;
                }
            } catch (Exception e) {
                log.warn("从Redis获取缓存失败，降级到内存缓存: {}", e.getMessage());
            }
        }
        
        // 降级到内存缓存
        CachedRecommendation cached = memoryCache.get(userId);
        if (cached != null && !cached.isExpired()) {
            Map<String, Object> data = new HashMap<>();
            data.put("novels", cached.novels);
            data.put("reasons", cached.reasons);
            return data;
        }
        return null;
    }
    
    public List<Novel> getCachedRecommendation(Long userId) {
        Map<String, Object> data = getCachedRecommendationWithReasons(userId);
        if (data != null && data.containsKey("novels")) {
            @SuppressWarnings("unchecked")
            List<Novel> novels = (List<Novel>) data.get("novels");
            return novels;
        }
        return null;
    }
    
    public void cacheRecommendationWithReasons(Long userId, List<Novel> novels, Map<Long, String> reasons) {
        Map<String, Object> data = new HashMap<>();
        data.put("novels", novels);
        data.put("reasons", reasons);
        
        // 先尝试缓存到 Redis
        if (redisTemplate != null) {
            try {
                String key = CACHE_KEY_PREFIX + userId;
                String json = objectMapper.writeValueAsString(data);
                redisTemplate.opsForValue().set(key, json, CACHE_TTL_MINUTES, TimeUnit.MINUTES);
                log.info("语义分析推荐（含理由）已缓存到Redis，用户ID: {}", userId);
                return;
            } catch (Exception e) {
                log.warn("缓存到Redis失败，降级到内存缓存: {}", e.getMessage());
            }
        }
        
        // 降级到内存缓存
        memoryCache.put(userId, new CachedRecommendation(new ArrayList<>(novels), new HashMap<>(reasons)));
        log.info("语义分析推荐（含理由）已缓存到内存，用户ID: {}", userId);
    }
    
    public void cacheRecommendation(Long userId, List<Novel> novels) {
        cacheRecommendationWithReasons(userId, novels, new HashMap<>());
    }
    
    public boolean hasValidCache(Long userId) {
        // 先检查 Redis
        if (redisTemplate != null) {
            try {
                String key = CACHE_KEY_PREFIX + userId;
                return Boolean.TRUE.equals(redisTemplate.hasKey(key));
            } catch (Exception e) {
                log.warn("检查Redis缓存失败，降级到内存缓存检查: {}", e.getMessage());
            }
        }
        
        // 降级到内存缓存
        CachedRecommendation cached = memoryCache.get(userId);
        return cached != null && !cached.isExpired();
    }
    
    public void clearCache(Long userId) {
        // 清除 Redis 缓存
        if (redisTemplate != null) {
            try {
                String key = CACHE_KEY_PREFIX + userId;
                redisTemplate.delete(key);
            } catch (Exception e) {
                log.warn("清除Redis缓存失败: {}", e.getMessage());
            }
        }
        
        // 清除内存缓存
        memoryCache.remove(userId);
    }
}
