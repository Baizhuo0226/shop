package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.service.CouponOrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/shop")
@RequiredArgsConstructor
public class OrderCouponController {
    private final CouponOrderService couponOrderService;
    @PostMapping("/orderCoupon")
    public Map<String , Object> orderCoupon(@RequestBody Coupon coupon) {
        Map<String , Object> request = new HashMap<>();
        boolean success = couponOrderService.orderCoupon(coupon.getCoupon_id());
        request.put("success" , success) ;
        return request ;
    }
}
