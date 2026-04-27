package com.example.yuxi_shop;

import com.example.yuxi_shop.service.GetAiResponseService;
import com.example.yuxi_shop.service.RedisIdService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@SpringBootTest
class YuxishopApplicationTests {
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private RedisIdService redisIdService;
    private ExecutorService es = Executors.newFixedThreadPool(300) ;
    @Test
    void contextLoads() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(300) ;
        Runnable task = () -> {
            for (int i = 0 ; i < 100 ; ++i) {
                long id = redisIdService.getNextId("order");
                System.out.println("id = " + id);
            }
            latch.countDown();
        };
        long begin = System.currentTimeMillis();
        for (int i = 0 ; i < 300 ; ++i) es.submit(task) ;
        long end = System.currentTimeMillis();
        latch.await();
        System.out.println("耗时：" + (end - begin));
    }

    @Test
    void testTime() {
        LocalDateTime now = LocalDateTime.now();
        System.out.println(now);
    }

}
