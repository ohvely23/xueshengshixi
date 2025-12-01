package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 求职申请视图对象
 */
@Data
public class JobApplicationVO {
    
    private Long id;
    
    private Long studentId;
    
    /**
     * 学生姓名
     */
    private String studentName;
    
    private Long positionId;
    
    /**
     * 岗位名称
     */
    private String positionName;
    
    private Long companyId;
    
    /**
     * 公司名称
     */
    private String companyName;
    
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
     * 申请状态：0-待审核 1-已查看 2-面试通知 3-已录用 4-已拒绝
     */
    private Integer status;
    
    /**
     * 企业反馈
     */
    private String companyFeedback;
    
    private LocalDateTime createTime;
}

