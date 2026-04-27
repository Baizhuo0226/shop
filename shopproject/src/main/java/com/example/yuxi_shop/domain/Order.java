package com.example.yuxi_shop.domain;

import lombok.Data;

@Data
public class Order {
    private long order_id;
    private long coupon_id;
    private long user_id;
    private int status;
}
