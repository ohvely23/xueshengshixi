package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学生视图对象
 */
@Data
public class StudentVO {
    
    private Long id;
    
    private Long userId;
    
    /**
     * 学号
     */
    private String studentNo;
    
    /**
     * 姓名
     */
    private String realName;
    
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
     * 导师姓名
     */
    private String teacherName;
    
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
    
    /**
     * 手机号
     */
    private String phone;
    
    /**
     * 邮箱
     */
    private String email;
    
    private LocalDateTime createTime;
}

