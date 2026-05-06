package com.example.yuxi_shop.service;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@RequiredArgsConstructor
@Service
public class RedisIdService {
    private static final long BEGIN_STAMP = 1640995200L;
    private static final long COUNT_BITS = 32;
    private final StringRedisTemplate stringRedisTemplate;
    //全局唯一ID
    public long getNextId(String key){
        LocalDateTime now = LocalDateTime.now();
        long nowSecond = now.toEpochSecond(ZoneOffset.UTC);
        long timestamp = nowSecond - BEGIN_STAMP;
        String date = now.format(DateTimeFormatter.ofPattern("yyyy:MM:dd"));
        long count = stringRedisTemplate.opsForValue().increment(key + date);
        return timestamp << COUNT_BITS | count ;
    }
}
