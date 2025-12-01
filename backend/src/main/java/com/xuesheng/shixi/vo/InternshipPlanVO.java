package com.xuesheng.shixi.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 实习计划VO
 */
@Data
public class InternshipPlanVO {
    private Long id;
    private Long teacherId;
    private Long studentId;
    private String studentName;  // 学生姓名
    private String planName;
    private LocalDate startDate;
    private LocalDate endDate;
    private String targets;
    private String planContent;
    private Integer status;
    private Integer progress;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}

