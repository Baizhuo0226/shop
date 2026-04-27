package com.example.yuxi_shop.mapper;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.domain.Shop;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ShopMapperImpl {
    List<Shop> getAllShop();
    List<Coupon> getCouponByShopId(@Param("shop_id")  long shop_id) ;
}
