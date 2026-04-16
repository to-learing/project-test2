package com.jiguang.info.service;

import java.util.List;
import java.util.Map;

/**
 * 评论点赞服务接口
 * 
 * @author DewuInfo Team
 */
public interface CommentLikeService {
    
    /**
     * 点赞评论
     * 
     * @param commentId 评论ID
     */
    void like(Long commentId);
    
    /**
     * 取消点赞评论
     * 
     * @param commentId 评论ID
     */
    void unlike(Long commentId);
    
    /**
     * 检查是否已点赞
     * 
     * @param commentId 评论ID
     * @return 是否已点赞
     */
    boolean isLiked(Long commentId);
    
    /**
     * 批量检查是否已点赞
     * 
     * @param commentIds 评论ID列表
     * @return 点赞状态映射 (commentId -> isLiked)
     */
    Map<Long, Boolean> batchCheckLiked(List<Long> commentIds);
}
