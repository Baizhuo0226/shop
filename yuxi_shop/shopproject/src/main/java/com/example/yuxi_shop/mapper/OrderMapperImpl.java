package com.example.yuxi_shop.mapper;

import com.example.yuxi_shop.domain.CouponOrder;
import com.example.yuxi_shop.domain.Order;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OrderMapperImpl {
    void saveOrder(@Param("couponOrder") CouponOrder couponOrder);
    List<Order> getCouponByUserId(@Param("user_id") long user_id);
}
