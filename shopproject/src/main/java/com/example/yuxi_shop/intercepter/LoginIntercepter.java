package com.example.yuxi_shop.intercepter;

import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.service.UserHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginIntercepter implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        UserDTO user = UserHandler.getUser();
        if (user == null) {
            request.setAttribute("error", "请先登录");
            response.sendRedirect("/shop/login");
            return false ;
        }
        return true;
    }
}
