package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Cart;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.mapper.CartImpl;
import com.example.yuxi_shop.service.UserHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/shop")
@RequiredArgsConstructor
public class CartController {
    private final CartImpl cartImpl;
    @GetMapping("/cart")
    public String cart(Model model){
        UserDTO user = UserHandler.getUser();
        if (user == null) {
            return "redirect:/shop/login";
        }
        List<Cart> carts = cartImpl.getCartByUserId(user.getId());
        model.addAttribute("carts" , carts) ;
        model.addAttribute("username" , user.getUsername()) ;
        return "cart";
    }
}
