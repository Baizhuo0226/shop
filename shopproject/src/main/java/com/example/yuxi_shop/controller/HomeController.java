package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.domain.Cart;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.mapper.CartImpl;
import com.example.yuxi_shop.service.UserHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/shop")
public class HomeController {
    @GetMapping("/home")
    public String homeGet(Model model){
        UserDTO user = UserHandler.getUser() ;
        model.addAttribute("username" , user.getUsername()) ;
        model.addAttribute("cartCount" , user.getCartCount()) ;
        model.addAttribute("orderCount" , user.getOrderCount()) ;
        System.out.println(user);
        return "home";
    }
}
