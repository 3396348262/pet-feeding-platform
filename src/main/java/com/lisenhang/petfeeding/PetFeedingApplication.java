package com.lisenhang.petfeeding;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 流浪动物投喂调度平台。
 * 启动后访问 http://localhost:8080 ；接口前缀 /api，除登录外均需请求头 X-Token。
 */
@SpringBootApplication
@MapperScan("com.lisenhang.petfeeding.mapper")
public class PetFeedingApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetFeedingApplication.class, args);
    }
}
