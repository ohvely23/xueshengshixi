package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 角色实体类 - RBAC
 */
@Data
@TableName("sys_role")
public class Role implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 角色代码：ADMIN, STUDENT, TEACHER, COMPANY
     */
    private String roleCode;
    
    /**
     * 角色名称
     */
    private String roleName;
    
    /**
     * 角色描述
     */
    private String description;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

