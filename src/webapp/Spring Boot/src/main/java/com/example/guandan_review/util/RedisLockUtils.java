package com.example.guandan_review.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import java.util.concurrent.TimeUnit;

@Component
public class RedisLockUtils {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    private static final String LOCK_PREFIX = "game:lock:";

    public boolean lock(String key, long expireTime) {
        String lockKey = LOCK_PREFIX + key;
        return Boolean.TRUE.equals(stringRedisTemplate.opsForValue().setIfAbsent(lockKey, "1", expireTime, TimeUnit.SECONDS));
    }

    public void unlock(String key) {
        String lockKey = LOCK_PREFIX + key;
        stringRedisTemplate.delete(lockKey);
    }
}