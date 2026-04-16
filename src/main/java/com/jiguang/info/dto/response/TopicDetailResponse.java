package com.jiguang.info.dto.response;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 话题详情响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class TopicDetailResponse {
    
    /**
     * 话题ID
     */
    private Long id;
    
    /**
     * 话题标题
     */
    private String title;
    
    /**
     * 话题内容
     */
    private String content;
    
    /**
     * 封面图
     */
    private String coverImage;
    
    /**
     * 图片列表
     */
    private List<String> images;
    
    /**
     * 发布者ID
     */
    private Long userId;
    
    /**
     * 发布者昵称
     */
    private String userNickname;
    
    /**
     * 发布者头像
     */
    private String userAvatar;
    
    /**
     * 标签列表
     */
    private List<String> tags;
    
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
     * 是否置顶
     */
    private Boolean isTop;
    
    /**
     * 是否精华
     */
    private Boolean isFeatured;
    
    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;
    
    /**
     * 是否为当前用户发布
     */
    private Boolean isOwner;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
