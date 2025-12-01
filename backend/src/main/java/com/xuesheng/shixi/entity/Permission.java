package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 权限实体类 - RBAC
 */
@Data
@TableName("sys_permission")
public class Permission implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 权限代码
     */
    private String permissionCode;
    
    /**
     * 权限名称
     */
    private String permissionName;
    
    /**
     * 资源类型：menu-菜单 button-按钮
     */
    private String resourceType;
    
    /**
     * 资源路径
     */
    private String resourcePath;
    
    /**
     * 父级ID
     */
    private Long parentId;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

