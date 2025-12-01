package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 企业视图对象
 */
@Data
public class CompanyVO {
    
    private Long id;
    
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
    
    /**
     * 邮箱
     */
    private String email;
    
    private LocalDateTime createTime;
}

