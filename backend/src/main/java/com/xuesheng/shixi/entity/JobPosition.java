package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 岗位信息表
 */
@Data
@TableName("job_position")
public class JobPosition implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 企业ID
     */
    private Long companyId;
    
    /**
     * 岗位名称
     */
    private String positionName;
    
    /**
     * 岗位类型
     */
    private String positionType;
    
    /**
     * 工作地点
     */
    private String workLocation;
    
    /**
     * 薪资范围
     */
    private String salaryRange;
    
    /**
     * 薪资最低值
     */
    private BigDecimal salaryMin;
    
    /**
     * 薪资最高值
     */
    private BigDecimal salaryMax;
    
    /**
     * 招聘人数
     */
    private Integer recruitNumber;
    
    /**
     * 已招人数
     */
    private Integer hiredNumber;
    
    /**
     * 岗位要求
     */
    private String requirements;
    
    /**
     * 岗位职责
     */
    private String responsibilities;
    
    /**
     * 岗位状态：0-招聘中 1-暂停投递 2-已下架
     */
    private Integer status;
    
    /**
     * 发布时间
     */
    private LocalDateTime publishTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

