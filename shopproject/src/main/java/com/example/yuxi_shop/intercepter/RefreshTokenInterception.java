package com.example.yuxi_shop.intercepter;

import cn.hutool.core.bean.BeanUtil;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.service.UserHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

public final class RefreshTokenInterception implements HandlerInterceptor {
    private final StringRedisTemplate redisTemplate;
    public RefreshTokenInterception(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Object Token = request.getSession().getAttribute("token");
        if (Token == null) return true ; // token过期或未登录
        String token = Token.toString() ;
        // 获取用户信息并将map转为UserDTO
        Map<Object, Object> userMap = redisTemplate.opsForHash().entries(token);
        if (userMap.isEmpty()) return true ; //可能为游客登陆
        UserDTO userDTO = BeanUtil.fillBeanWithMap(userMap, new UserDTO(), true);
        UserHandler.saveUser(userDTO);
        return true; //放行
    }
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserHandler.removeUser();
    }
}
