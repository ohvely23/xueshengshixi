package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 实习计划表
 */
@Data
@TableName("internship_plan")
public class InternshipPlan implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 导师ID
     */
    private Long teacherId;
    
    /**
     * 计划名称
     */
    private String planName;
    
    /**
     * 计划内容
     */
    private String planContent;
    
    /**
     * 开始日期
     */
    private LocalDate startDate;
    
    /**
     * 结束日期
     */
    private LocalDate endDate;
    
    /**
     * 目标要求
     */
    private String targets;
    
    /**
     * 完成状态：0-未开始 1-进行中 2-超前 3-落后 4-已完成
     */
    private Integer status;
    
    /**
     * 完成进度（百分比）
     */
    private Integer progress;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

