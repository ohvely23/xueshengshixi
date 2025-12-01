package com.xuesheng.shixi.dto;

import lombok.Data;

/**
 * 登录响应
 */
@Data
public class LoginResponse {
    
    private String token;
    private String tokenHead;
    private Long userId;
    private String username;
    private String realName;
    private String roleCode;
    private String roleName;
    private Integer firstLogin;
}

