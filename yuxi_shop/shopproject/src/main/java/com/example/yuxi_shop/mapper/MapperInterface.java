package com.example.yuxi_shop.mapper;

import com.example.yuxi_shop.domain.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface MapperInterface {
    User getUserById(@Param("id") long id);
    List<User> getAllUsers();
    User getUserByName(@Param("username") String username);
    User getUserByPhone(@Param("phonenumber") String phonenumber);
    void incrCartCount(@Param("id") long id);
    void incrOrderCount(@Param("id") long id);
    void decrCartCount(@Param("id") long id);
    void decrOrderCount(@Param("id") long id);
}
