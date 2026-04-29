package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * 评论实体类
 * 支持文章评论和话题评论
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_comment")
public class Comment extends BaseEntity {
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 图片列表（JSON数组）
     */
    private String images;
    
    /**
     * 业务类型 1-文章 2-话题
     */
    private Integer bizType;
    
    /**
     * 业务ID（文章ID或话题ID）
     */
    private Long bizId;
    
    /**
     * 评论者ID
     */
    private Long userId;
    
    /**
     * 用户类型 1-普通用户 2-管理员
     */
    private Integer userType;
    
    /**
     * 父评论ID（0表示一级评论）
     */
    private Long parentId;
    
    /**
     * 根评论ID（用于嵌套回复）
     */
    private Long rootId;
    
    /**
     * 被回复用户ID
     */
    private Long replyUserId;
    
    /**
     * 点赞数
     */
    private Long likeCount;
    
    /**
     * 回复数（子评论数量）
     */
    private Long replyCount;
    
    /**
     * 是否为作者评论 0-否 1-是
     */
    private Integer isAuthor;
    
    /**
     * 状态 0-待审核 1-正常 2-已删除
     */
    private Integer status;
    
    /**
     * 是否置顶 0-否 1-是
     */
    private Integer isTop;
    
    /**
     * 子评论列表（非数据库字段）
     */
    @TableField(exist = false)
    private List<Comment> children;
    
    /**
     * 当前用户是否已点赞（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isLiked;
}
