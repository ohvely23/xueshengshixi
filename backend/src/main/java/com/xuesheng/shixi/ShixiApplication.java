package com.xuesheng.shixi;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 学生实习管理系统 - 主启动类
 */
@SpringBootApplication
@MapperScan("com.xuesheng.shixi.mapper")
public class ShixiApplication {
    public static void main(String[] args) {
        SpringApplication.run(ShixiApplication.class, args);
        System.out.println("========================================");
        System.out.println("学生实习管理系统启动成功！");
        System.out.println("访问地址: http://localhost:8080/api");
        System.out.println("========================================");
    }
}

