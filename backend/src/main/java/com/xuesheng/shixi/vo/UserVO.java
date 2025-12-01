package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户视图对象
 */
@Data
public class UserVO {
    
    private Long id;
    
    private String username;
    
    private String realName;
    
    private String email;
    
    private String phone;
    
    /**
     * 账号状态：0-正常 1-封禁
     */
    private Integer status;
    
    /**
     * 角色编码
     */
    private String roleCode;
    
    /**
     * 角色名称
     */
    private String roleName;
    
    /**
     * 是否首次登录：0-否 1-是
     */
    private Integer firstLogin;
    
    /**
     * 头像
     */
    private String avatar;
    
    private LocalDateTime createTime;
}

