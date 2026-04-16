package com.jiguang.info.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 文章列表项响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class ArticleListResponse {
    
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
     * 作者名称
     */
    private String authorName;
    
    /**
     * 作者头像
     */
    private String authorAvatar;
    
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
     * 是否推荐
     */
    private Boolean isRecommend;
    
    /**
     * 是否仅会员可见
     */
    private Boolean isMemberOnly;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}
