package com.example.yuxi_shop.service;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.example.yuxi_shop.domain.User;
import com.example.yuxi_shop.dto.UserDTO;
import com.example.yuxi_shop.mapper.MapperInterface;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class LoginService {
    private static final int EXPIRE_TIME = 30 ;
    private final StringRedisTemplate stringRedisTemplate;
    private final MapperInterface mapper;
    public void login(String phone , HttpSession session) {
        User user = mapper.getUserByPhone(phone);
        UserDTO userDTO = new UserDTO() ;
        BeanUtils.copyProperties(user , userDTO);
        Map<String, Object> userMap = BeanUtil.beanToMap(userDTO, new HashMap<>(),
                CopyOptions.create()
                        .setIgnoreNullValue(true)
                        .setFieldValueEditor((fieldName, fieldValue) -> fieldValue.toString()));
        String token = UUID.randomUUID().toString();
        session.setAttribute("token", token);
        stringRedisTemplate.opsForHash().putAll(token, userMap);
        stringRedisTemplate.expire(token, EXPIRE_TIME, TimeUnit.MINUTES);
        UserHandler.saveUser(userDTO);
    }
}
