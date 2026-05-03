package com.hnkj.campuspracticesystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// 1. 导入 MP 的自动配置类
import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;

@SpringBootApplication(exclude = {
        // 2. 关键：禁用 MP 的自动配置，防止它去加载不存在的 Spring Boot 类
        MybatisPlusAutoConfiguration.class
})
@MapperScan("com.hnkj.campuspracticesystem.mapper") // 确保这里有扫描你的 Mapper
public class CampusPracticeSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(CampusPracticeSystemApplication.class, args);
    }
}