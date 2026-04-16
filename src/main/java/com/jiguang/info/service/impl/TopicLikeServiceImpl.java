package com.jiguang.info.service.impl;

import com.jiguang.info.common.ResultCode;
import com.jiguang.info.entity.TopicLike;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.TopicLikeMapper;
import com.jiguang.info.mapper.TopicMapper;
import com.jiguang.info.service.TopicLikeService;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 话题点赞服务实现类
 * 
 * 关键优化：
 * 1. 使用"恢复"策略而非"新增"策略处理重复点赞
 * 2. 唯一索引不包含 deleted 字段，避免键冲突
 * 3. 使用 Redis 分布式锁防止并发问题
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicLikeServiceImpl implements TopicLikeService {
    
    private final TopicLikeMapper topicLikeMapper;
    private final TopicMapper topicMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 点赞锁 Key 前缀
     */
    private static final String LIKE_LOCK_PREFIX = "topic:like:lock:";
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long topicId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 构建锁 Key
        String lockKey = LIKE_LOCK_PREFIX + userId + ":" + topicId;
        
        // 尝试获取锁（防止并发重复点赞）
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            throw new BusinessException("操作过于频繁，请稍后再试");
        }
        
        try {
            // 查询点赞记录（包括已删除的）
            TopicLike existingRecord = topicLikeMapper.selectByUserAndTopic(userId, topicId);
            
            if (existingRecord == null) {
                // 不存在记录，新建点赞
                TopicLike topicLike = new TopicLike();
                topicLike.setUserId(userId);
                topicLike.setTopicId(topicId);
                topicLikeMapper.insert(topicLike);
                
                // 增加话题点赞数
                topicMapper.incrementLikeCount(topicId);
                
                log.debug("用户 {} 点赞话题 {} 成功（新建）", userId, topicId);
            } else if (existingRecord.getDeleted() == 1) {
                // 存在已删除的记录，恢复点赞
                topicLikeMapper.restoreLike(existingRecord.getId());
                
                // 增加话题点赞数
                topicMapper.incrementLikeCount(topicId);
                
                log.debug("用户 {} 点赞话题 {} 成功（恢复）", userId, topicId);
            } else {
                // 已经点赞过，抛出异常
                throw new BusinessException(ResultCode.ALREADY_LIKED);
            }
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlike(Long topicId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 查找有效的点赞记录
        TopicLike likeRecord = topicLikeMapper.selectValidByUserAndTopic(userId, topicId);
        if (likeRecord == null) {
            throw new BusinessException(ResultCode.NOT_LIKED);
        }
        
        // 取消点赞（软删除）
        int rows = topicLikeMapper.cancelLike(likeRecord.getId());
        if (rows > 0) {
            // 减少话题点赞数
            topicMapper.decrementLikeCount(topicId);
            
            log.debug("用户 {} 取消点赞话题 {} 成功", userId, topicId);
        }
    }
    
    @Override
    public boolean isLiked(Long topicId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        
        TopicLike likeRecord = topicLikeMapper.selectValidByUserAndTopic(userId, topicId);
        return likeRecord != null;
    }
    
    @Override
    public Map<Long, Boolean> batchCheckLiked(List<Long> topicIds) {
        Long userId = UserContext.getUserId();
        if (userId == null || topicIds == null || topicIds.isEmpty()) {
            return Collections.emptyMap();
        }
        
        List<Long> likedIds = topicLikeMapper.selectLikedTopicIds(userId, topicIds);
        Set<Long> likedSet = new HashSet<>(likedIds);
        
        Map<Long, Boolean> result = new HashMap<>();
        for (Long id : topicIds) {
            result.put(id, likedSet.contains(id));
        }
        return result;
    }
}
