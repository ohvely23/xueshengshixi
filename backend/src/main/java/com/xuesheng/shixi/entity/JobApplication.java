package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 求职申请表
 */
@Data
@TableName("job_application")
public class JobApplication implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 学生ID
     */
    private Long studentId;
    
    /**
     * 岗位ID
     */
    private Long positionId;
    
    /**
     * 企业ID
     */
    private Long companyId;
    
    /**
     * 简历路径
     */
    private String resumePath;
    
    /**
     * 求职信
     */
    private String coverLetter;
    
    /**
     * 是否同时发送给导师
     */
    private Integer sendToTeacher;
    
    /**
     * 申请状态：0-待审核 1-已查看 2-面试通知 3-已录用 4-已拒绝 5-实习结束待确认 6-实习已完成
     */
    private Integer status;
    
    /**
     * 企业反馈
     */
    private String companyFeedback;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

