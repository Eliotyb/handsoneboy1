package com.community.groupon;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
@MapperScan("com.community.groupon.mapper")
public class GrouponApplication {

    public static void main(String[] args) {
        SpringApplication.run(GrouponApplication.class, args);
        System.out.println("======================================");
        System.out.println("  🚀 Groupon秒杀系统后端启动成功！");
        System.out.println("  📍 访问地址: http://localhost:8081");
        System.out.println("  👤 测试账号: admin / 123456");
        System.out.println("  👤 测试账号: user1 / 123456");
        System.out.println("  👤 测试账号: user2 / 123456");
        System.out.println("======================================");
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOriginPatterns("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}
