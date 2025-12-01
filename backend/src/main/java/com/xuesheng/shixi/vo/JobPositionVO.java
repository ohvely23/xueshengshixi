package com.xuesheng.shixi.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 岗位视图对象
 */
@Data
public class JobPositionVO {
    
    private Long id;
    
    private Long companyId;
    
    /**
     * 企业名称
     */
    private String companyName;
    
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
    
    private LocalDateTime createTime;
}

