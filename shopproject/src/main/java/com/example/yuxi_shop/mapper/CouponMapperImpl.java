package com.example.yuxi_shop.mapper;

import com.example.yuxi_shop.domain.Coupon;
import org.apache.ibatis.annotations.Param;

public interface CouponMapperImpl {
    void addCoupon(@Param("coupon") Coupon coupon);
    Coupon getCouponById(@Param("coupon_id") long coupon_id);
    void declineCoupon(@Param("coupon_id") long coupon_id);
}
