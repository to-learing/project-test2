package com.jiguang.info.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章详情响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class ArticleDetailResponse {
    
    /**
     * 文章ID
     */
    private Long id;
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 文章摘要
     */
    private String summary;
    
    /**
     * 封面图
     */
    private String coverImage;
    
    /**
     * 文章内容（富文本）
     */
    private String content;
    
    /**
     * 文章类型
     */
    private Integer articleType;
    
    /**
     * 作者ID
     */
    private Long authorId;
    
    /**
     * 作者名称
     */
    private String authorName;
    
    /**
     * 作者头像
     */
    private String authorAvatar;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 阅读量
     */
    private Long viewCount;
    
    /**
     * 点赞数
     */
    private Long likeCount;
    
    /**
     * 评论数
     */
    private Long commentCount;
    
    /**
     * 当前用户是否已点赞
     */
    private Boolean isLiked;
    
    /**
     * 当前用户是否已收藏
     */
    private Boolean isFavorited;
    
    /**
     * 是否仅会员可见
     */
    private Boolean isMemberOnly;
    
    /**
     * 内容是否被截断（非会员时为true）
     */
    private Boolean isTruncated;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
