package com.example.yuxi_shop.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.example.yuxi_shop.domain.Cart;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.mapper.CartImpl;
import com.example.yuxi_shop.mapper.MapperInterface;
import com.example.yuxi_shop.service.UserHandler;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/shop")
@RequiredArgsConstructor
public class RemoveCartController {
    private final CartImpl cartImpl ;
    private final MapperInterface mapper ;
    private final StringRedisTemplate stringRedisTemplate ;
    @PostMapping("/removeFromCart")
    public String removeFromCart(@RequestBody Cart cart , HttpSession session) {
        UserDTO user = UserHandler.getUser();
        cartImpl.removeCart(cart.getCart_id());
        mapper.decrCartCount(user.getId());
        UserHandler.decrCartCount();
        Object Token = session.getAttribute("token");
        String token = Token.toString() ;
        user = UserHandler.getUser() ;
        Map<String, Object> userMap = BeanUtil.beanToMap(user, new HashMap<>(),
                CopyOptions.create()
                        .setIgnoreNullValue(true)
                        .setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()));
        stringRedisTemplate.opsForHash().putAll(token, userMap);
        return "redirect:/shop/cart" ;
    }
}
