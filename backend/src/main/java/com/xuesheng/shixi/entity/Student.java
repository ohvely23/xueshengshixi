package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 学生信息表
 */
@Data
@TableName("student_info")
public class Student implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    /**
     * 学号
     */
    private String studentNo;
    
    /**
     * 专业
     */
    private String major;
    
    /**
     * 班级
     */
    private String className;
    
    /**
     * 年级
     */
    private String grade;
    
    /**
     * 导师ID
     */
    private Long teacherId;
    
    /**
     * 个人简介
     */
    private String profile;
    
    /**
     * 简历文件路径
     */
    private String resumePath;
    
    /**
     * 实习状态：0-未开始 1-实习中 2-已完成
     */
    private Integer internshipStatus;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

