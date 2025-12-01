package com.xuesheng.shixi;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 密码测试工具
 * 用于生成和验证BCrypt密码
 */
public class PasswordTest {
    
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        String rawPassword = "123456";
        String encodedPassword = encoder.encode(rawPassword);
        
        System.out.println("原始密码: " + rawPassword);
        System.out.println("加密后的密码: " + encodedPassword);
        System.out.println();
        
        // 验证已存在的密码哈希
        String existingHash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6V.vO";
        boolean matches = encoder.matches(rawPassword, existingHash);
        System.out.println("验证数据库中的密码: " + matches);
        
        // 测试新生成的密码
        boolean matches2 = encoder.matches(rawPassword, encodedPassword);
        System.out.println("验证新生成的密码: " + matches2);
    }
}

