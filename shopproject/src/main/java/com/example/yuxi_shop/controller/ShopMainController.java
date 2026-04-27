package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.domain.Shop;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.mapper.ShopMapperImpl;
import com.example.yuxi_shop.service.GetShopService;
import com.example.yuxi_shop.service.UserHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.logging.Handler;

@Controller
@RequestMapping("/shop")
@RequiredArgsConstructor
public class ShopMainController {
    private final ShopMapperImpl shopMapper ;
    private final GetShopService getShopService;
    @GetMapping("/main")
    public String shopMain(Model model){
        UserDTO user = UserHandler.getUser();
        List<Shop> shops = getShopService.getAllShop() ;
        model.addAttribute("shops" , shops) ;
        model.addAttribute("username" , user.getUsername()) ;
        return "mainshop";
    }
}
