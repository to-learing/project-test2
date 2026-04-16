package com.jiguang.info.service;

import java.util.List;
import java.util.Map;

/**
 * 话题点赞服务接口
 * 
 * @author DewuInfo Team
 */
public interface TopicLikeService {
    
    /**
     * 点赞话题
     * 
     * @param topicId 话题ID
     */
    void like(Long topicId);
    
    /**
     * 取消点赞话题
     * 
     * @param topicId 话题ID
     */
    void unlike(Long topicId);
    
    /**
     * 检查是否已点赞
     * 
     * @param topicId 话题ID
     * @return 是否已点赞
     */
    boolean isLiked(Long topicId);
    
    /**
     * 批量检查是否已点赞
     * 
     * @param topicIds 话题ID列表
     * @return 点赞状态映射 (topicId -> isLiked)
     */
    Map<Long, Boolean> batchCheckLiked(List<Long> topicIds);
}
