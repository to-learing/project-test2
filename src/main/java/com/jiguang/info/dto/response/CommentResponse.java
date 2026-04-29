package com.jiguang.info.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 评论响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class CommentResponse {
    
    /**
     * 评论ID
     */
    private Long id;
    
    /**
     * 评论内容
     */
    private String content;
    
    /**
     * 图片列表
     */
    private List<String> images;
    
    /**
     * 评论者ID
     */
    private Long userId;
    
    /**
     * 评论者昵称
     */
    private String userNickname;
    
    /**
     * 评论者头像
     */
    private String userAvatar;
    
    /**
     * 是否为作者评论
     */
    private Boolean isAuthor;
    
    /**
     * 被回复用户ID
     */
    private Long replyUserId;
    
    /**
     * 被回复用户昵称
     */
    private String replyUserNickname;
    
    /**
     * 点赞数
     */
    private Long likeCount;
    
    /**
     * 回复数（子评论数量）
     */
    private Long replyCount;
    
    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;
    
    /**
     * 子评论列表
     */
    private List<CommentResponse> children;
    
    /**
     * 子评论总数
     */
    private Integer childrenCount;
    
    /**
     * 是否置顶
     */
    private Boolean isTop;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
