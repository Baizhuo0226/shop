package com.example.yuxi_shop.domain;

import lombok.Data;

@Data
public class CouponOrder {
    private long order_id ;
    private long user_id ;
    private long coupon_id ;
    private int status ; // 0:未使用 1:已使用 2:已过期
}
