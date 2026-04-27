package com.example.yuxi_shop.controller;

import com.example.yuxi_shop.service.UserHandler;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/shop")
public class LogoutController {
    @PostMapping("/logout")
    public String logout(HttpSession session){
        UserHandler.removeUser();
        session.invalidate();
        return "login";
    }
}
