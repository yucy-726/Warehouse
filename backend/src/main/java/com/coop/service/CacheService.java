package com.coop.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存操作封装。
 *
 * 设计要点（面试考点）：
 * 1. 缓存降级：Redis 不可用时静默降级为直接查库，主流程不受缓存故障影响；
 * 2. 缓存空值：支持写入空标记，防止缓存穿透（查询不存在的数据）；
 * 3. 一致性：由调用方在 DB 更新后调用 delete 失效缓存（Cache Aside：先更新库，再删缓存）。
 */
@Service
public class CacheService {

    private static final Logger log = LoggerFactory.getLogger(CacheService.class);

    @Autowired(required = false)
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 读缓存；Redis 异常或未配置时返回 null，调用方自动回源数据库
     */
    public Object get(String key) {
        try {
            if (redisTemplate == null) {
                return null;
            }
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.warn("Redis 读取失败，降级为查库: key={}, reason={}", key, e.getMessage());
            return null;
        }
    }

    /**
     * 写缓存（秒级 TTL），异常静默忽略
     */
    public void set(String key, Object value, long ttlSeconds) {
        try {
            if (redisTemplate == null) {
                return;
            }
            redisTemplate.opsForValue().set(key, value, ttlSeconds, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.warn("Redis 写入失败，忽略: key={}, reason={}", key, e.getMessage());
        }
    }

    /**
     * 删除缓存（支持批量），异常静默忽略
     */
    public void delete(String... keys) {
        try {
            if (redisTemplate == null) {
                return;
            }
            redisTemplate.delete(Arrays.asList(keys));
        } catch (Exception e) {
            log.warn("Redis 删除失败，忽略: keys={}, reason={}", Arrays.toString(keys), e.getMessage());
        }
    }
}
