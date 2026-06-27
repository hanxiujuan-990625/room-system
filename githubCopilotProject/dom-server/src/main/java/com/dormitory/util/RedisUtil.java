package com.dormitory.util;

import com.dormitory.constant.SystemConstants;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * Redis工具类
 */
@Component
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;

    public RedisUtil(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /** 获取完整Key */
    private String buildKey(String key) {
        return SystemConstants.REDIS_KEY_PREFIX + key;
    }

    /** 设置缓存 */
    public void set(String key, Object value) {
        redisTemplate.opsForValue().set(buildKey(key), value);
    }

    /** 设置缓存（带过期时间，秒） */
    public void set(String key, Object value, long timeout) {
        redisTemplate.opsForValue().set(buildKey(key), value, timeout, TimeUnit.SECONDS);
    }

    /** 获取缓存 */
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        Object value = redisTemplate.opsForValue().get(buildKey(key));
        return (T) value;
    }

    /** 删除缓存 */
    public void delete(String key) {
        redisTemplate.delete(buildKey(key));
    }

    /** 判断是否存在 */
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(buildKey(key)));
    }

    /** 设置过期时间 */
    public boolean expire(String key, long timeout) {
        return Boolean.TRUE.equals(redisTemplate.expire(buildKey(key), timeout, TimeUnit.SECONDS));
    }
}
