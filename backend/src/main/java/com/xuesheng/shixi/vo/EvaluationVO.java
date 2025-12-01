package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评价视图对象
 */
@Data
public class EvaluationVO {
    
    private Long id;
    
    private Long evaluatorId;
    
    /**
     * 评价人姓名
     */
    private String evaluatorName;
    
    private Long evaluatedId;
    
    /**
     * 被评价人姓名
     */
    private String evaluatedName;
    
    /**
     * 评价类型：1-导师评价学生 2-学生评价导师 3-企业评价学生 4-学生评价企业
     */
    private Integer evaluationType;
    
    /**
     * 关联ID
     */
    private Long relatedId;
    
    /**
     * 评分
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 是否匿名
     */
    private Integer isAnonymous;
    
    private LocalDateTime createTime;
}

