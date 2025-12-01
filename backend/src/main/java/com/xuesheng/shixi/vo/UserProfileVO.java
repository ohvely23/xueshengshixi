package com.xuesheng.shixi.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户个人信息VO
 */
@Data
public class UserProfileVO {
    // 基本信息
    private Long id;
    private String username;
    private String realName;
    private String phone;
    private String email;
    private LocalDateTime createTime;
    
    // 角色信息
    private String roleCode;
    private String roleName;
    
    // 学生特有字段
    private Long studentId;
    private String studentNo;
    private String major;
    private String className;
    private String grade;
    private Long teacherId;
    private String teacherName;
    
    // 导师特有字段
    private Long teacherInfoId;
    private String teacherNo;
    private String title;
    private String department;
    private String expertise;
    
    // 企业特有字段
    private Long companyId;
    private String companyName;
    private String creditCode;
    private String companyType;
    private String industry;
    private String scale;
    private String address;
}

