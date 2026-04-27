package com.example.yuxi_shop.service;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.mapper.CouponMapperImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AddCouponService {
    private static final String KEY_PREFIX = "stock:";
    private final CouponMapperImpl couponMapper;
    private final StringRedisTemplate stringRedisTemplate;
    public void addCoupon(Coupon coupon) {
        couponMapper.addCoupon(coupon);
        int stock = coupon.getStock();
        stringRedisTemplate.opsForValue().set(KEY_PREFIX + coupon.getCoupon_id() , Integer.toString(stock));
    }
}
