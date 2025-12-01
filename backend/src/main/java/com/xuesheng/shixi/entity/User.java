package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
@TableName("sys_user")
public class User implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    
    private String password;
    
    private String realName;
    
    private String email;
    
    private String phone;
    
    /**
     * 账号状态：0-正常 1-封禁
     */
    private Integer status;
    
    /**
     * 是否首次登录：0-否 1-是
     */
    private Integer firstLogin;
    
    /**
     * 头像
     */
    private String avatar;
    
    /**
     * 逻辑删除
     */
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

