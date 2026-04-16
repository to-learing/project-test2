package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 话题实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_topic")
public class Topic extends BaseEntity {
    
    /**
     * 话题标题
     */
    private String title;
    
    /**
     * 话题内容（富文本）
     */
    private String content;
    
    /**
     * 封面图URL
     */
    private String coverImage;
    
    /**
     * 图片列表（JSON数组）
     */
    private String images;
    
    /**
     * 发布者ID
     */
    private Long userId;
    
    /**
     * 用户类型 1-普通用户 2-管理员
     */
    private Integer userType;
    
    /**
     * 话题标签（JSON数组）
     */
    private String tags;
    
    /**
     * 点赞数
     */
    private Long likeCount;
    
    /**
     * 评论数
     */
    private Long commentCount;
    
    /**
     * 浏览数
     */
    private Long viewCount;
    
    /**
     * 是否置顶 0-否 1-是
     */
    private Integer isTop;
    
    /**
     * 是否精华 0-否 1-是
     */
    private Integer isFeatured;
    
    /**
     * 状态 0-待审核 1-已发布 2-已下架
     */
    private Integer status;
    
    /**
     * 当前用户是否已点赞（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isLiked;
}
