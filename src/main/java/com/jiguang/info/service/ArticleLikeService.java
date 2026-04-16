package com.jiguang.info.service;

import java.util.List;
import java.util.Map;

/**
 * 文章点赞服务接口
 * 
 * @author DewuInfo Team
 */
public interface ArticleLikeService {
    
    /**
     * 点赞文章
     * 
     * @param articleId 文章ID
     */
    void like(Long articleId);
    
    /**
     * 取消点赞文章
     * 
     * @param articleId 文章ID
     */
    void unlike(Long articleId);
    
    /**
     * 检查是否已点赞
     * 
     * @param articleId 文章ID
     * @return 是否已点赞
     */
    boolean isLiked(Long articleId);
    
    /**
     * 批量检查是否已点赞
     * 
     * @param articleIds 文章ID列表
     * @return 点赞状态映射 (articleId -> isLiked)
     */
    Map<Long, Boolean> batchCheckLiked(List<Long> articleIds);
}
