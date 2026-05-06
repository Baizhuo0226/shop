package com.example.yuxi_shop.service;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.domain.CouponOrder;
import com.example.yuxi_shop.domain.User;
import com.example.yuxi_shop.mapper.CouponMapperImpl;
import com.example.yuxi_shop.mapper.MapperInterface;
import com.example.yuxi_shop.mapper.OrderMapperImpl;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
@Log4j2
@RequiredArgsConstructor
public class CouponOrderService {
    private final RedisIdService redisIdService;
    private final CouponMapperImpl couponMapper;
    private final OrderMapperImpl orderMapper;
    private final MapperInterface mapperInterface;
    private final StringRedisTemplate stringRedisTemplate;
    private final RedissonClient redissonClient ;
    private static final DefaultRedisScript<Long> SCRIPT ;
    private static final String STREAM_NAME;
    private ExecutorService es = Executors.newFixedThreadPool(10);
    private final AtomicBoolean running = new AtomicBoolean(true);
    static {
        STREAM_NAME = "stream.order";
        SCRIPT = new DefaultRedisScript<>();
        SCRIPT.setLocation(new ClassPathResource("order.lua"));
        SCRIPT.setResultType(Long.class);
    }
    @PostConstruct
    public void init() {
        createStreamAndConsumerGroup() ;
        es.submit(new solveMessage());
    }
    @PreDestroy
    public void destroy() {
        log.info("正在关闭优惠券订单服务...");
        running.set(false);
        es.shutdown();
        try {
            if (!es.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) {
                es.shutdownNow();
            }
        } catch (InterruptedException e) {
            es.shutdownNow();
            Thread.currentThread().interrupt();
        }
        log.info("优惠券订单服务已关闭");
    }

    private void createStreamAndConsumerGroup() {
        try {
            stringRedisTemplate.opsForStream().createGroup(STREAM_NAME,"g1");
            log.info("创建消费者组成功：g1");
        } catch (Exception e) {
            log.info("消费者组已存在或创建失败：{}", e.getMessage());
        }
    }
    private class solveMessage implements Runnable {
        @Override
        public void run() {
            System.out.println("hello");
            while (running.get()) {
                try {
                    // 获取消息
                    List<MapRecord<String, Object, Object>> read = stringRedisTemplate.opsForStream().read(
                            Consumer.from("g1", "c1"),
                            StreamReadOptions.empty().count(1).block(Duration.ofSeconds(2000)),
                            StreamOffset.create(STREAM_NAME, ReadOffset.lastConsumed())
                    );
                    if (read == null || read.isEmpty()) {
                        continue ;
                    }
                    MapRecord<String, Object, Object> record = read.get(0);
                    Map<Object, Object> values = record.getValue();
                    CouponOrder couponOrder = BeanUtil.fillBeanWithMap(values, new CouponOrder(), true);
                    log.info(couponOrder);
                    createCouponOrder(couponOrder) ;
                    // 确认消息
                    stringRedisTemplate.opsForStream().acknowledge(STREAM_NAME, "g1" ,record.getId());
                } catch (Exception e) {
                    pendingSolve();
                    log.info("处理失败：{}", e.getMessage());
                }
            }
        }
        private void pendingSolve() {
            while (running.get()) {
                try {
                    // 获取pending中未处理消息
                    List<MapRecord<String, Object, Object>> read = stringRedisTemplate.opsForStream().read(
                            Consumer.from("g1", "c1"),
                            StreamReadOptions.empty().count(1),
                            StreamOffset.create(STREAM_NAME, ReadOffset.from("0"))
                    );
                    if (read == null || read.isEmpty()) {
                        break ;
                    }
                    MapRecord<String, Object, Object> record = read.get(0);
                    Map<Object, Object> values = record.getValue();
                    CouponOrder couponOrder = BeanUtil.fillBeanWithMap(values, new CouponOrder(), true);
                    createCouponOrder(couponOrder) ;
                    stringRedisTemplate.opsForStream().acknowledge(STREAM_NAME, "g1" ,record.getId());
                } catch (Exception e) {
                    log.info("处理失败：{}", e.getMessage());
                }
            }
        }
    }
    @SentinelResource(value = "orderCoupon" , fallback = "orderCouponFallback")
    @Transactional
    public boolean orderCoupon(long coupon_id) {
        long order_id = redisIdService.getNextId("order");
        Long result = stringRedisTemplate.execute(SCRIPT,
                Collections.emptyList(),
                Long.toString(order_id),
                Long.toString(UserHandler.getUser().getId()),
                Long.toString(coupon_id));
        int r = result.intValue() ;
        log.info(r);
        return r == 0;
    }
    public boolean orderCouponFallback(long coupon_id , Throwable e) {
        log.error("降级处理:{}" , e.getMessage());
        return false ;
    }

    @SentinelResource(value = "createCouponOrder" , fallback = "createCouponOrderFallback")
    @Transactional
    public void createCouponOrder(CouponOrder couponOrder) {
        RLock lock = redissonClient.getLock("coupon:" + couponOrder.getCoupon_id());
        boolean isLock = lock.tryLock();
        if (!isLock) {
            log.info("获取锁失败");
            return;
        }
        try {
            int count = mapperInterface.getUserById(couponOrder.getUser_id()).getOrderCount();
            if (count > 0) {
                log.info("限购一单");
                return;
            }
            couponMapper.declineCoupon(couponOrder.getCoupon_id());
            mapperInterface.incrOrderCount(couponOrder.getUser_id());
            couponOrder.setStatus(0);
            orderMapper.saveOrder(couponOrder);
        } finally {
            lock.unlock();
        }
    }

    public void createCouponOrderFallback(CouponOrder couponOrder , Throwable e) {
        log.error("降级处理:{}" , e.getMessage());
    }

//    @Transactional
//    public boolean orderCoupon(long coupon_id) {
//        Coupon coupon = couponMapper.getCouponById(coupon_id);
//        LocalDateTime now = LocalDateTime.now();
//        if (now.isBefore(coupon.getBegin()) || now.isAfter(coupon.getEnd())) {
//            log.info("不在规定时间内");
//            return false;
//        }
//        if (coupon.getStock() <= 0) {
//            log.info("库存不足");
//            return false;
//        }
//        long user_id = UserHandler.getUser().getId();
//        //redis互斥锁实现 ：
//        RedisLock redisLock = new RedisLock(stringRedisTemplate , "coupon:" + coupon_id);
//        boolean success = redisLock.lock();
//        log.info("锁状态:{}", success);
//        if (!success) {
//            log.info("获取锁失败");
//            return false;
//        }
//        boolean couponOrderSuccess = createCouponOrder(coupon_id, user_id);
//        redisLock.unlock();
//        return couponOrderSuccess;
//    }

//    private boolean createCouponOrder(long coupon_id , long user_id) {
//        User user = mapperInterface.getUserById(user_id);
//        int count = user.getOrderCount();
//        log.info("user:{}" , user);
//        if (count > 0) {
//            log.info("用户已经购买过优惠券");
//            return false;
//        }
//        CouponOrder couponOrder = new CouponOrder();
//        couponMapper.declineCoupon(coupon_id);
//        mapperInterface.incrOrderCount(user_id);
//        long order_id = redisIdService.getNextId("order");
//        couponOrder.setCoupon_id(coupon_id);
//        couponOrder.setOrder_id(order_id);
//        couponOrder.setStatus(0);
//        couponOrder.setUser_id(user_id);
//        orderMapper.saveOrder(couponOrder);
//        return true ;
//    }
}
