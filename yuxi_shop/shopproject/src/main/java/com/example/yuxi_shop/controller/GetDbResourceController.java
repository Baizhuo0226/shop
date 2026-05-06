package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Shop;
import com.example.yuxi_shop.service.GetShopService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class GetDbResourceController {
    private final GetShopService getShopService;
    @PostMapping("/getAllShops")
    public List<Shop> getAllShops() {
        return getShopService.getAllShop();
    }
}
