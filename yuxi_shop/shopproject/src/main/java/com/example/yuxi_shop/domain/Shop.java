package com.example.yuxi_shop.domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class Shop implements Serializable {
    private long shop_id;
    private long coupon_id ;
    private String shop_name ;
    private int average_price ;
    private String description ;
    private List<Coupon> coupons ;
}
