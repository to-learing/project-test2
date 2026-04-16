package com.jiguang.info.service.impl;

import com.jiguang.info.common.ResultCode;
import com.jiguang.info.entity.ArticleLike;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.ArticleLikeMapper;
import com.jiguang.info.mapper.ArticleMapper;
import com.jiguang.info.service.ArticleLikeService;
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
 * 文章点赞服务实现类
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
public class ArticleLikeServiceImpl implements ArticleLikeService {
    
    private final ArticleLikeMapper articleLikeMapper;
    private final ArticleMapper articleMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 点赞锁 Key 前缀
     */
    private static final String LIKE_LOCK_PREFIX = "article:like:lock:";
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void like(Long articleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 构建锁 Key
        String lockKey = LIKE_LOCK_PREFIX + userId + ":" + articleId;
        
        // 尝试获取锁（防止并发重复点赞）
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 5, TimeUnit.SECONDS);
        if (Boolean.FALSE.equals(locked)) {
            throw new BusinessException("操作过于频繁，请稍后再试");
        }
        
        try {
            // 查询点赞记录（包括已删除的）
            ArticleLike existingRecord = articleLikeMapper.selectByUserAndArticle(userId, articleId);
            
            if (existingRecord == null) {
                // 不存在记录，新建点赞
                ArticleLike articleLike = new ArticleLike();
                articleLike.setUserId(userId);
                articleLike.setArticleId(articleId);
                articleLikeMapper.insert(articleLike);
                
                // 增加文章点赞数
                articleMapper.incrementLikeCount(articleId);
                
                log.debug("用户 {} 点赞文章 {} 成功（新建）", userId, articleId);
            } else if (existingRecord.getDeleted() == 1) {
                // 存在已删除的记录，恢复点赞
                articleLikeMapper.restoreLike(existingRecord.getId());
                
                // 增加文章点赞数
                articleMapper.incrementLikeCount(articleId);
                
                log.debug("用户 {} 点赞文章 {} 成功（恢复）", userId, articleId);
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
    public void unlike(Long articleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 查找有效的点赞记录
        ArticleLike likeRecord = articleLikeMapper.selectValidByUserAndArticle(userId, articleId);
        if (likeRecord == null) {
            throw new BusinessException(ResultCode.NOT_LIKED);
        }
        
        // 取消点赞（软删除）
        int rows = articleLikeMapper.cancelLike(likeRecord.getId());
        if (rows > 0) {
            // 减少文章点赞数
            articleMapper.decrementLikeCount(articleId);
            log.debug("用户 {} 取消点赞文章 {} 成功", userId, articleId);
        }
    }
    
    @Override
    public boolean isLiked(Long articleId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        
        ArticleLike likeRecord = articleLikeMapper.selectValidByUserAndArticle(userId, articleId);
        return likeRecord != null;
    }
    
    @Override
    public Map<Long, Boolean> batchCheckLiked(List<Long> articleIds) {
        Long userId = UserContext.getUserId();
        if (userId == null || articleIds == null || articleIds.isEmpty()) {
            return Collections.emptyMap();
        }
        
        List<Long> likedIds = articleLikeMapper.selectLikedArticleIds(userId, articleIds);
        Set<Long> likedSet = new HashSet<>(likedIds);
        
        Map<Long, Boolean> result = new HashMap<>();
        for (Long id : articleIds) {
            result.put(id, likedSet.contains(id));
        }
        return result;
    }
}
