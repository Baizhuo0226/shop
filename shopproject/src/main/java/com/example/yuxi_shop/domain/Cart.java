package com.example.yuxi_shop.domain;

import lombok.Data;

@Data
public class Cart {
    private long cart_id;
    private long user_id;
    private long shop_id ;
    private int average_price;
    private String shop_name ;
}
