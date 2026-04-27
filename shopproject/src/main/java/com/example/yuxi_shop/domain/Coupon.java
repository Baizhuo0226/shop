package com.example.yuxi_shop.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Coupon implements Serializable {
    private long coupon_id ;
    private int stock ;
    private LocalDateTime begin , end ;
    private int status ;
    private int shop_id ;
    private String shop_name ;
    private int money ;
}
