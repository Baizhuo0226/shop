package com.example.yuxi_shop.service;

import com.example.yuxi_shop.mapper.MapperInterface;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Service
@Log4j2
@RequiredArgsConstructor
public class RandomService {
    private final MapperInterface mapper;
    private final StringRedisTemplate redisTemplate;
    public void sendCode(String phone){
        SecureRandom random = new SecureRandom();
        int verificationCode = 1000 + random.nextInt(9000 - 1);
        log.info("验证码：{}", verificationCode);
        redisTemplate.opsForValue().set(phone , String.valueOf(verificationCode));
        redisTemplate.expire(phone , 1 , TimeUnit.MINUTES);
        return ;
    }
}
