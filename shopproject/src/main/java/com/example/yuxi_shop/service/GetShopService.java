package com.example.yuxi_shop.service;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.domain.Shop;

import com.example.yuxi_shop.mapper.ShopMapperImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RMap;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GetShopService {
    private final RedissonClient redissonClient ;
    private final ShopMapperImpl shopMapper ;
    public List<Shop> getAllShop() {
        log.info("ai正在调用");
        RMap<String, List<Shop>> shops = redissonClient.getMap("shops");
        if (shops.isEmpty()) {
            List<Shop> myShops = shopMapper.getAllShop();
            for (Shop shop : myShops) {
                List<Coupon> coupons = shopMapper.getCouponByShopId(shop.getShop_id()) ;
                shop.setCoupons(coupons);
            }
            shops.put("all", myShops) ;
            return myShops ;
        }
        return shops.get("all");
    }
}
