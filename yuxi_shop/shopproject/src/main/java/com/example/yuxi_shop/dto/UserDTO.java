package com.example.yuxi_shop.dto;

import com.example.yuxi_shop.domain.Cart;
import lombok.Data;

import java.util.List;

@Data
public class UserDTO {
    private long id ;
    private String username ;
    private int cartCount ;
    private int orderCount ;
}
