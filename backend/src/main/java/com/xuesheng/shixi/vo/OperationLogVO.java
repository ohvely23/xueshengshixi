package com.xuesheng.shixi.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 操作日志视图对象
 */
@Data
public class OperationLogVO {
    
    private Long id;
    
    private Long operatorId;
    
    /**
     * 操作人姓名
     */
    private String operatorName;
    
    /**
     * 操作类型
     */
    private String operationType;
    
    /**
     * 操作描述
     */
    private String description;
    
    /**
     * 操作模块
     */
    private String module;
    
    /**
     * 请求方法
     */
    private String method;
    
    /**
     * 请求参数
     */
    private String params;
    
    /**
     * IP地址
     */
    private String ipAddress;
    
    /**
     * 操作结果：0-失败 1-成功
     */
    private Integer status;
    
    /**
     * 错误信息
     */
    private String errorMsg;
    
    private LocalDateTime createTime;
}

