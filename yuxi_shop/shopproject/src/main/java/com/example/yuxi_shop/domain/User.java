package com.example.yuxi_shop.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class User {
    private String username;
    private String password;
    private String phonenumber;
    private long id;
    private int cartCount ;
    private int orderCount ;
}
