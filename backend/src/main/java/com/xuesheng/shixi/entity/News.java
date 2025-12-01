package com.xuesheng.shixi.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 招聘推荐新闻表
 */
@Data
@TableName("news")
public class News implements Serializable {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    /**
     * 发布者ID（导师）
     */
    private Long publisherId;
    
    /**
     * 新闻标题
     */
    private String title;
    
    /**
     * 新闻内容
     */
    private String content;
    
    /**
     * 封面图片
     */
    private String coverImage;
    
    /**
     * 新闻类型：1-招聘推荐 2-实习指导 3-通知公告
     */
    private Integer newsType;
    
    /**
     * 浏览次数
     */
    private Integer viewCount;
    
    /**
     * 发布状态：0-草稿 1-已发布
     */
    private Integer status;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

