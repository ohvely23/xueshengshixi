package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 企业信息表
 */
@Data
@TableName("company_info")
public class Company implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 企业负责人用户ID
     */
    private Long userId;
    
    /**
     * 企业名称
     */
    private String companyName;
    
    /**
     * 统一社会信用代码
     */
    private String creditCode;
    
    /**
     * 企业类型
     */
    private String companyType;
    
    /**
     * 行业
     */
    private String industry;
    
    /**
     * 规模
     */
    private String scale;
    
    /**
     * 地址
     */
    private String address;
    
    /**
     * 企业介绍
     */
    private String introduction;
    
    /**
     * 企业logo
     */
    private String logo;
    
    /**
     * 联系人
     */
    private String contactPerson;
    
    /**
     * 联系电话
     */
    private String contactPhone;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

