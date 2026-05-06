package com.example.yuxi_shop.mapper;

import com.example.yuxi_shop.domain.Cart;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CartImpl {
    List<Cart> getCartByUserId(@Param("user_id") long user_id);
    void addCart(@Param("cart") Cart cart);
    void removeCart(@Param("cart_id") long cart_id);
}
