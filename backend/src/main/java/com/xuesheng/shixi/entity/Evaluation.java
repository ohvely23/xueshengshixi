package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 评价表（通用）
 */
@Data
@TableName("evaluation")
public class Evaluation implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 评价类型：1-导师评价学生 2-学生评价导师 3-企业评价学生 4-学生评价企业
     */
    private Integer evaluationType;
    
    /**
     * 评价人ID
     */
    private Long evaluatorId;
    
    /**
     * 被评价人ID
     */
    private Long evaluatedId;
    
    /**
     * 关联ID（企业ID或其他）
     */
    private Long relatedId;
    
    /**
     * 评分（1-5）
     */
    private Integer rating;
    
    /**
     * 评价内容
     */
    private String content;
    
    /**
     * 是否匿名：0-否 1-是
     */
    private Integer isAnonymous;
    
    /**
     * 评价标签（JSON格式）
     */
    private String tags;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

