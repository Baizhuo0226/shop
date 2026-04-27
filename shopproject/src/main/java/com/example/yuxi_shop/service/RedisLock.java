package com.example.yuxi_shop.service;

import com.example.yuxi_shop.implement.ILock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
public class RedisLock implements ILock {
    private static final String KEY_PREFIX = "lock:";
    private static final int DEFAULT_TIMEOUT = 30;
    private static final DefaultRedisScript<Long> SCRIPT ;
    private static final String ID_PREFIX = UUID.randomUUID().toString() ;
    private final StringRedisTemplate stringRedisTemplate ;
    private final String name ;
    static {
        SCRIPT = new DefaultRedisScript<>();
        SCRIPT.setLocation(new ClassPathResource("unlock.lua"));
        SCRIPT.setResultType(Long.class);
    }

    public RedisLock(StringRedisTemplate stringRedisTemplate , String name) {
        this.name = name;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public boolean lock() {
        long ThreadId = Thread.currentThread().getId();
        log.info("获取锁");
        return Boolean.TRUE.equals(stringRedisTemplate.opsForValue().setIfAbsent(KEY_PREFIX + name, ID_PREFIX + ThreadId, DEFAULT_TIMEOUT, TimeUnit.MINUTES));
    }

    @Override
    public void unlock() {
        stringRedisTemplate.execute(SCRIPT,
                Collections.singletonList(KEY_PREFIX + name) ,
                ID_PREFIX + Thread.currentThread().getId()) ;
        log.info("释放锁成功");
    }
}
