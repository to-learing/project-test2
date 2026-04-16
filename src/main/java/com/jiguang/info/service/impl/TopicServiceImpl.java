package com.jiguang.info.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.common.PageResult;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.dto.request.TopicCreateRequest;
import com.jiguang.info.dto.request.TopicQueryRequest;
import com.jiguang.info.dto.response.TopicDetailResponse;
import com.jiguang.info.dto.response.TopicListResponse;
import com.jiguang.info.entity.TopicLike;
import com.jiguang.info.entity.Topic;
import com.jiguang.info.entity.Admin;
import com.jiguang.info.entity.User;
import com.jiguang.info.entity.UserFollow;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.AdminMapper;
import com.jiguang.info.mapper.CommentMapper;
import com.jiguang.info.mapper.TopicLikeMapper;
import com.jiguang.info.mapper.TopicMapper;
import com.jiguang.info.mapper.UserFollowMapper;
import com.jiguang.info.mapper.UserMapper;
import com.jiguang.info.service.TopicService;
import com.jiguang.info.service.TopicTagService;
import com.jiguang.info.util.ContentUtil;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 话题服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicServiceImpl extends ServiceImpl<TopicMapper, Topic> implements TopicService {
    
    private final TopicLikeMapper topicLikeMapper;
    private final CommentMapper commentMapper;
    private final UserFollowMapper userFollowMapper;
    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final TopicTagService topicTagService;

    /**
     * 浏览防刷 Key 前缀
     */
    private static final String VIEW_LIMIT_PREFIX = "topic:view:";
    
    @Override
    public PageResult<TopicListResponse> getTopicList(TopicQueryRequest request) {
        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StrUtil.isNotBlank(request.getKeyword())) {
            wrapper.and(w -> w
                    .like(Topic::getTitle, request.getKeyword())
                    .or()
                    .like(Topic::getContent, request.getKeyword())
                    .or()
                    .like(Topic::getTags, request.getKeyword())
            );
        }
        
        // 标签筛选
        if (StrUtil.isNotBlank(request.getTag())) {
            wrapper.like(Topic::getTags, request.getTag());
        }
        
        // 用户筛选
        if (request.getUserId() != null) {
            wrapper.eq(Topic::getUserId, request.getUserId());
        }
        
        // 只看关注用户的话题
        if (Boolean.TRUE.equals(request.getFollowingOnly())) {
            Long currentUserId = UserContext.getUserId();
            if (currentUserId == null) {
                // 未登录时返回空列表
                return PageResult.of(Collections.emptyList(), 1L, (long) request.getPageSize(), 0L);
            }
            // 查询当前用户关注的所有用户ID
            List<Long> followingUserIds = userFollowMapper.selectList(
                new LambdaQueryWrapper<UserFollow>()
                    .eq(UserFollow::getUserId, currentUserId)
                    .eq(UserFollow::getDeleted, 0)
                    .select(UserFollow::getFollowedUserId)
            ).stream().map(UserFollow::getFollowedUserId).collect(Collectors.toList());
            
            if (followingUserIds.isEmpty()) {
                // 没有关注任何人，返回空列表
                return PageResult.of(Collections.emptyList(), 1L, (long) request.getPageSize(), 0L);
            }
            wrapper.in(Topic::getUserId, followingUserIds);
        }
        
        // 只看精华
        if (Boolean.TRUE.equals(request.getIsFeatured())) {
            wrapper.eq(Topic::getIsFeatured, 1);
        }
        
        // 已发布状态
        wrapper.eq(Topic::getStatus, 1);
        
        // 排序逻辑：置顶优先，然后根据sortBy参数排序
        wrapper.orderByDesc(Topic::getIsTop);
        String sortBy = request.getSortBy();
        if ("hot".equals(sortBy)) {
            // 热门：按点赞数排序
            wrapper.orderByDesc(Topic::getLikeCount);
        } else {
            // 推荐(recommend)和最新(latest)：都按创建时间排序
            wrapper.orderByDesc(Topic::getCreateTime);
        }
        
        // 分页查询
        Page<Topic> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Topic> resultPage = baseMapper.selectPage(page, wrapper);
        
        // 转换为响应DTO
        List<TopicListResponse> records = resultPage.getRecords().stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());
        
        return PageResult.of(records, resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
    }
    
    @Override
    public TopicDetailResponse getTopicDetail(Long id) {
        Topic topic = baseMapper.selectById(id);
        if (topic == null || topic.getStatus() != 1) {
            throw new BusinessException(ResultCode.TOPIC_NOT_FOUND);
        }
        
        // 增加浏览量（防刷）
        incrementViewCount(id);
        
        // 转换为响应DTO
        TopicDetailResponse response = new TopicDetailResponse();
        BeanUtil.copyProperties(topic, response);
        
        // 通过userId查询用户信息（根据userType区分普通用户和管理员）
        if (topic.getUserId() != null) {
            if (topic.getUserType() != null && topic.getUserType() == 2) {
                // 管理员创建的话题，从sys_admin表获取信息
                Admin admin = adminMapper.selectById(topic.getUserId());
                if (admin != null) {
                    response.setUserNickname(admin.getRealName() != null ? admin.getRealName() : admin.getUsername());
                    response.setUserAvatar(admin.getAvatar());
                }
            } else {
                // 普通用户创建的话题，从t_user表获取信息
                User user = userMapper.selectById(topic.getUserId());
                if (user != null) {
                    response.setUserNickname(user.getNickname());
                    response.setUserAvatar(user.getAvatar());
                }
            }
        }
        
        // 解析图片列表
        if (StrUtil.isNotBlank(topic.getImages())) {
            response.setImages(JSONUtil.toList(topic.getImages(), String.class));
        } else {
            response.setImages(Collections.emptyList());
        }
        
        // 解析标签列表
        if (StrUtil.isNotBlank(topic.getTags())) {
            response.setTags(JSONUtil.toList(topic.getTags(), String.class));
        } else {
            response.setTags(Collections.emptyList());
        }
        
        response.setIsTop(topic.getIsTop() != null && topic.getIsTop() == 1);
        response.setIsFeatured(topic.getIsFeatured() != null && topic.getIsFeatured() == 1);
        
        // 查询当前用户是否点赞
        Long userId = UserContext.getUserId();
        if (userId != null) {
            TopicLike topicLike = topicLikeMapper.selectValidByUserAndTopic(userId, id);
            response.setIsLiked(topicLike != null);
            response.setIsOwner(userId.equals(topic.getUserId()));
        } else {
            response.setIsLiked(false);
            response.setIsOwner(false);
        }
        
        return response;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createTopic(TopicCreateRequest request) {
        User currentUser = UserContext.getUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // XSS过滤
        String title = ContentUtil.filterXss(request.getTitle());
        String content = ContentUtil.filterXss(request.getContent());
        
        Topic topic = new Topic();
        topic.setTitle(title);
        topic.setContent(content);
        topic.setUserId(currentUser.getId());
        
        // 处理图片列表
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            topic.setImages(JSONUtil.toJsonStr(request.getImages()));
            // 设置第一张为封面图
            topic.setCoverImage(request.getImages().get(0));
        }
        
        // 处理标签：确保标签存在于话题标签表中，不存在则创建
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            // 批量获取或创建标签（如果标签不存在则创建）
            topicTagService.batchGetOrCreate(request.getTags());
            // 增加标签使用次数
            topicTagService.incrementUseCounts(request.getTags());
            // 保存标签到话题
            topic.setTags(JSONUtil.toJsonStr(request.getTags()));
        }
        
        // 初始化统计数据
        topic.setLikeCount(0L);
        topic.setCommentCount(0L);
        topic.setViewCount(0L);
        topic.setIsTop(0);
        topic.setIsFeatured(0);
        topic.setStatus(1); // 直接发布，如需审核可改为0
        
        baseMapper.insert(topic);
        
        log.info("用户 {} 发布话题成功, topicId: {}", currentUser.getId(), topic.getId());
        
        return topic.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteTopic(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        Topic topic = baseMapper.selectById(id);
        if (topic == null) {
            throw new BusinessException(ResultCode.TOPIC_NOT_FOUND);
        }
        
        // 只有作者可以删除
        if (!userId.equals(topic.getUserId())) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        // 1. 逻辑删除关联评论的点赞记录
        int deletedCommentLikes = commentMapper.softDeleteCommentLikesByBiz(2, id);
        // 2. 逻辑删除关联评论（biz_type=2 话题评论）
        int deletedComments = commentMapper.softDeleteByBiz(2, id);
        // 3. 逻辑删除话题点赞记录
        int deletedTopicLikes = topicLikeMapper.softDeleteByTopicId(id);
        // 4. 逻辑删除话题本体
        baseMapper.deleteById(id);
        
        log.info("用户 {} 删除话题成功, topicId: {}, 级联删除评论{}条, 评论点赞{}条, 话题点赞{}条", userId, id, deletedComments, deletedCommentLikes, deletedTopicLikes);
    }
    
    /**
     * 增加浏览量（防刷）
     */
    private void incrementViewCount(Long id) {
        Long userId = UserContext.getUserId();
        String key = VIEW_LIMIT_PREFIX + id + ":" + (userId != null ? userId : "anonymous");
        
        Boolean exists = redisTemplate.hasKey(key);
        if (Boolean.TRUE.equals(exists)) {
            return;
        }
        
        redisTemplate.opsForValue().set(key, "1", 5, TimeUnit.MINUTES);
        baseMapper.incrementViewCount(id);
    }
    
    /**
     * 转换为列表响应DTO
     */
    private TopicListResponse toListResponse(Topic topic) {
        TopicListResponse response = new TopicListResponse();
        BeanUtil.copyProperties(topic, response);
        
        // 通过userId查询用户信息（根据userType区分普通用户和管理员）
        if (topic.getUserId() != null) {
            if (topic.getUserType() != null && topic.getUserType() == 2) {
                // 管理员创建的话题，从sys_admin表获取信息
                Admin admin = adminMapper.selectById(topic.getUserId());
                if (admin != null) {
                    response.setUserNickname(admin.getRealName() != null ? admin.getRealName() : admin.getUsername());
                    response.setUserAvatar(admin.getAvatar());
                }
            } else {
                // 普通用户创建的话题，从t_user表获取信息
                User user = userMapper.selectById(topic.getUserId());
                if (user != null) {
                    response.setUserNickname(user.getNickname());
                    response.setUserAvatar(user.getAvatar());
                }
            }
        }
        
        // 解析图片列表
        if (StrUtil.isNotBlank(topic.getImages())) {
            response.setImages(JSONUtil.toList(topic.getImages(), String.class));
        } else {
            response.setImages(Collections.emptyList());
        }
        
        // 解析标签列表
        if (StrUtil.isNotBlank(topic.getTags())) {
            response.setTags(JSONUtil.toList(topic.getTags(), String.class));
        } else {
            response.setTags(Collections.emptyList());
        }
        
        // 生成摘要：截取内容前100个字符
        if (StrUtil.isNotBlank(topic.getContent())) {
            String content = topic.getContent();
            response.setSummary(content.length() > 100 ? content.substring(0, 100) + "..." : content);
        }
        
        // 设置浏览数
        response.setViewCount(topic.getViewCount());
        
        response.setIsTop(topic.getIsTop() != null && topic.getIsTop() == 1);
        response.setIsFeatured(topic.getIsFeatured() != null && topic.getIsFeatured() == 1);
        
        // 查询当前用户是否点赞
        Long userId = UserContext.getUserId();
        if (userId != null) {
            TopicLike topicLike = topicLikeMapper.selectValidByUserAndTopic(userId, topic.getId());
            response.setIsLiked(topicLike != null);
        } else {
            response.setIsLiked(false);
        }
        
        return response;
    }
    
    @Override
    public PageResult<TopicListResponse> getMyTopics(TopicQueryRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 构建查询条件
        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<>();
        // 只查询当前用户的话题
        wrapper.eq(Topic::getUserId, userId);
        // 按创建时间倒序
        wrapper.orderByDesc(Topic::getCreateTime);
        
        // 分页查询
        Page<Topic> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Topic> resultPage = baseMapper.selectPage(page, wrapper);
        
        // 转换为响应DTO
        List<TopicListResponse> records = resultPage.getRecords().stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());
        
        return PageResult.of(records, resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
    }
}
