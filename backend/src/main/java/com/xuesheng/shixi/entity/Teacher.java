package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 导师信息表
 */
@Data
@TableName("teacher_info")
public class Teacher implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    /**
     * 工号
     */
    private String teacherNo;
    
    /**
     * 职称
     */
    private String title;
    
    /**
     * 所属院系
     */
    private String department;
    
    /**
     * 专业领域
     */
    private String expertise;
    
    /**
     * 个人简介
     */
    private String profile;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

