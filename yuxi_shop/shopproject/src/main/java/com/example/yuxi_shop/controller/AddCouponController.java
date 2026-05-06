package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.mapper.CouponMapperImpl;
import com.example.yuxi_shop.service.AddCouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AddCouponController {
    private final AddCouponService addCouponService;
    @PostMapping("/addCoupon")
    public String addCoupon(@RequestBody Coupon coupon){
        addCouponService.addCoupon(coupon);
        return "success" ;
    }
}
