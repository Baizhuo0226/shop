package com.example.yuxi_shop.config;

import com.example.yuxi_shop.intercepter.LoginIntercepter;
import com.example.yuxi_shop.intercepter.RefreshTokenInterception;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    @Autowired
    private StringRedisTemplate redisTemplate ;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginIntercepter()).addPathPatterns(
                "/shop/**"
        ).excludePathPatterns(
                "/shop/login",
                "/shop/code" ,
                "/test"
        ).order(1);
        registry.addInterceptor(new RefreshTokenInterception(redisTemplate)).order(0) ;
    }
}
