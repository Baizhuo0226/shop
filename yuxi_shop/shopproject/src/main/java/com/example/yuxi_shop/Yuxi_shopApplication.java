package com.example.yuxi_shop;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
@MapperScan(basePackages = "com.example.yuxi_shop.mapper")
public class Yuxi_shopApplication {

    public static void main(String[] args) {
        SpringApplication.run(Yuxi_shopApplication.class, args);
    }

}
