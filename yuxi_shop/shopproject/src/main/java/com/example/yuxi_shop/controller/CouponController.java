package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Coupon;
import com.example.yuxi_shop.domain.Order;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.mapper.CouponMapperImpl;
import com.example.yuxi_shop.mapper.OrderMapperImpl;
import com.example.yuxi_shop.mapper.ShopMapperImpl;
import com.example.yuxi_shop.service.UserHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;
@RequiredArgsConstructor
@Controller
@RequestMapping("/shop")
public class CouponController {
    private final OrderMapperImpl orderMapper;
    private final CouponMapperImpl couponMapper;
    @GetMapping("/coupon")
    public String coupon(Model model){
        UserDTO user = UserHandler.getUser();
        List<Order> orders = orderMapper.getCouponByUserId(user.getId());
        List<Coupon> coupons = new ArrayList<>() ;
        for (Order order : orders) {
            Coupon coupon = couponMapper.getCouponById(order.getCoupon_id());
            coupons.add(coupon) ;
        }
        System.out.println(coupons);
        model.addAttribute("coupons" , coupons) ;
        model.addAttribute("count" , coupons.size()) ;
        return "coupon";
    }
}
