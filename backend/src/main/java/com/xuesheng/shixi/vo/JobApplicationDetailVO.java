package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 求职申请详情视图对象
 * 包含学生信息、导师信息、各类评价等完整信息
 */
@Data
public class JobApplicationDetailVO {
    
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
    
    /**
     * 导师信息
     */
    private TeacherInfo teacherInfo;
    
    /**
     * 导师对学生的评价列表
     */
    private List<EvaluationVO> teacherEvaluations;
    
    /**
     * 学生对导师的评价列表
     */
    private List<EvaluationVO> studentEvaluations;
    
    /**
     * 前企业对学生的评价列表
     */
    private List<EvaluationVO> companyEvaluations;
    
    /**
     * 导师信息内部类
     */
    @Data
    public static class TeacherInfo {
        private Long teacherId;
        private String teacherName;
        private String phone;
        private String email;
    }
}

