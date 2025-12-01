package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 周报表
 */
@Data
@TableName("weekly_report")
public class WeeklyReport implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 企业ID
     */
    private Long companyId;
    
    /**
     * 周报标题
     */
    private String title;
    
    /**
     * 本周工作内容
     */
    private String workContent;
    
    /**
     * 本周收获
     */
    private String gains;
    
    /**
     * 遇到的问题
     */
    private String problems;
    
    /**
     * 下周计划
     */
    private String nextWeekPlan;
    
    /**
     * 周报开始日期
     */
    private LocalDate weekStartDate;
    
    /**
     * 周报结束日期
     */
    private LocalDate weekEndDate;
    
    /**
     * 企业负责人评价
     */
    private String companyComment;
    
    /**
     * 导师评价
     */
    private String teacherComment;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

