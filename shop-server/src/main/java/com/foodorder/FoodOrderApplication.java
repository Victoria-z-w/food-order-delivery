package com.foodorder;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;

/**
 * 餐饮点餐系统后端启动类
 */
@SpringBootApplication(exclude = {RedisAutoConfiguration.class})
@MapperScan("com.foodorder.mapper")
public class FoodOrderApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodOrderApplication.class, args);
    }
}
