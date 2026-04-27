package com.example.yuxi_shop.service;

import com.example.yuxi_shop.dto.UserDTO;

public class UserHandler {
    private static final ThreadLocal<UserDTO> tl = new ThreadLocal<>();
    public static void saveUser(UserDTO user) {
        tl.set(user);
    }

    public static UserDTO getUser() {
        return tl.get();
    }

    public static void removeUser() {
        tl.remove();
    }

    public static void decrCartCount() {
        UserDTO user = tl.get();
        user.setCartCount(user.getCartCount() - 1);
    }

    public static void incrCartCount() {
        UserDTO user = tl.get();
        user.setCartCount(user.getCartCount() + 1);
    }
    //将方法作为静态资源，在类加载时就存在在方法区中，所有线程共用一个tl，节省空间也便于使用（不用重新new对象）

}
