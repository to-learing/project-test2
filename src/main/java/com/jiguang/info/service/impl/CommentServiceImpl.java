package com.jiguang.info.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONException;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.common.PageResult;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.dto.request.CommentCreateRequest;
import com.jiguang.info.dto.response.CommentResponse;
import com.jiguang.info.entity.Article;
import com.jiguang.info.entity.Comment;
import com.jiguang.info.entity.CommentLike;
import com.jiguang.info.entity.Topic;
import com.jiguang.info.entity.Admin;
import com.jiguang.info.entity.User;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.AdminMapper;
import com.jiguang.info.mapper.ArticleMapper;
import com.jiguang.info.mapper.CommentLikeMapper;
import com.jiguang.info.mapper.CommentMapper;
import com.jiguang.info.mapper.TopicMapper;
import com.jiguang.info.mapper.UserMapper;
import com.jiguang.info.service.CommentService;
import com.jiguang.info.util.ContentUtil;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 评论服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {
    
    private final ArticleMapper articleMapper;
    private final TopicMapper topicMapper;
    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final CommentLikeMapper commentLikeMapper;
    
    /**
     * 业务类型常量
     */
    private static final int BIZ_TYPE_ARTICLE = 1;
    private static final int BIZ_TYPE_TOPIC = 2;
    
    @Override
    public PageResult<CommentResponse> getCommentList(Integer bizType, Long bizId, Integer pageNum, Integer pageSize) {
        // 默认每个评论显示3条子评论
        return getCommentListWithChildren(bizType, bizId, pageNum, pageSize, 3);
    }
    
    @Override
    public PageResult<CommentResponse> getCommentListWithChildren(Integer bizType, Long bizId, Integer pageNum, Integer pageSize, Integer childrenLimit) {
        // 查询一级评论 - 置顶优先，然后按创建时间降序
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getBizType, bizType)
                .eq(Comment::getBizId, bizId)
                .eq(Comment::getParentId, 0)  // 一级评论
                .eq(Comment::getStatus, 1)
                .orderByDesc(Comment::getIsTop)
                .orderByDesc(Comment::getCreateTime);
        
        Page<Comment> page = new Page<>(pageNum, pageSize);
        Page<Comment> resultPage = baseMapper.selectPage(page, wrapper);
        
        // 获取当前用户ID
        Long userId = UserContext.getUserId();
        
        // 查询所有一级评论的子评论（根据rootId获取）
        List<Long> rootIds = resultPage.getRecords().stream()
                .map(Comment::getId)
                .collect(Collectors.toList());
        
        Map<Long, List<Comment>> childrenMap = Collections.emptyMap();
        Map<Long, Long> childrenCountMap = Collections.emptyMap();
        
        if (!rootIds.isEmpty()) {
            // 查询每个一级评论的子评论总数
            childrenCountMap = rootIds.stream()
                    .collect(Collectors.toMap(
                            rootId -> rootId,
                            rootId -> baseMapper.selectCount(new LambdaQueryWrapper<Comment>()
                                    .eq(Comment::getRootId, rootId)
                                    .eq(Comment::getStatus, 1))
                    ));
            
            // 查询每个一级评论的前N条子评论
            Map<Long, Long> finalChildrenCountMap = childrenCountMap;
            childrenMap = rootIds.stream()
                    .collect(Collectors.toMap(
                            rootId -> rootId,
                            rootId -> {
                                LambdaQueryWrapper<Comment> childWrapper = new LambdaQueryWrapper<>();
                                childWrapper.eq(Comment::getRootId, rootId)
                                        .eq(Comment::getStatus, 1)
                                        .orderByAsc(Comment::getCreateTime)
                                        .last("LIMIT " + childrenLimit);
                                return baseMapper.selectList(childWrapper);
                            }
                    ));
        }
        
        // 转换为响应DTO
        Map<Long, List<Comment>> finalChildrenMap = childrenMap;
        Map<Long, Long> finalChildrenCountMap = childrenCountMap;
        List<CommentResponse> records = resultPage.getRecords().stream()
                .map(comment -> toResponseWithChildren(
                        comment, 
                        finalChildrenMap.getOrDefault(comment.getId(), Collections.emptyList()), 
                        finalChildrenCountMap.getOrDefault(comment.getId(), 0L).intValue(),
                        userId))
                .collect(Collectors.toList());
        
        return PageResult.of(records, resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
    }
    
    @Override
    public PageResult<CommentResponse> getChildComments(Long parentId, Integer pageNum, Integer pageSize) {
        // 获取当前用户ID
        Long userId = UserContext.getUserId();
        
        // 查询子评论（根据rootId获取）
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getRootId, parentId)
                .eq(Comment::getStatus, 1)
                .orderByAsc(Comment::getCreateTime);
        
        Page<Comment> page = new Page<>(pageNum, pageSize);
        Page<Comment> resultPage = baseMapper.selectPage(page, wrapper);
        
        // 转换为响应DTO
        List<CommentResponse> records = resultPage.getRecords().stream()
                .map(comment -> toResponse(comment, Collections.emptyList(), userId))
                .collect(Collectors.toList());
        
        return PageResult.of(records, resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createComment(CommentCreateRequest request) {
        User currentUser = UserContext.getUser();
        if (currentUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 验证业务对象是否存在
        Long authorId = validateBizAndGetAuthorId(request.getBizType(), request.getBizId());
        
        // XSS过滤
        String content = ContentUtil.filterXss(request.getContent());
        
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setBizType(request.getBizType());
        comment.setBizId(request.getBizId());
        comment.setUserId(currentUser.getId());
        comment.setLikeCount(0L);
        comment.setStatus(1);
        
        // 判断是否为作者评论
        comment.setIsAuthor(currentUser.getId().equals(authorId) ? 1 : 0);
        
        // 处理图片
        if (request.getImages() != null && !request.getImages().isEmpty()) {
            comment.setImages(JSONUtil.toJsonStr(request.getImages()));
        }
        
        // 处理回复
        if (request.getParentId() != null && request.getParentId() > 0) {
            Comment parentComment = baseMapper.selectById(request.getParentId());
            if (parentComment == null) {
                throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
            }
            
            comment.setParentId(request.getParentId());
            // 设置根评论ID：如果父评论是一级评论，则rootId为父评论ID，否则使用父评论的rootId
            comment.setRootId(parentComment.getRootId() != null && parentComment.getRootId() > 0 
                    ? parentComment.getRootId() : parentComment.getId());
            
            // 设置被回复用户ID
            if (request.getReplyUserId() != null) {
                comment.setReplyUserId(request.getReplyUserId());
            } else {
                comment.setReplyUserId(parentComment.getUserId());
            }
        } else {
            comment.setParentId(0L);
            comment.setRootId(0L);
        }
        
        baseMapper.insert(comment);
        
        // 更新业务对象的评论数
        if (request.getBizType() == BIZ_TYPE_ARTICLE) {
            articleMapper.incrementCommentCount(request.getBizId());
        } else if (request.getBizType() == BIZ_TYPE_TOPIC) {
            topicMapper.incrementCommentCount(request.getBizId());
        }
        
        log.info("用户 {} 发表评论成功, commentId: {}", currentUser.getId(), comment.getId());
        
        return comment.getId();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long id) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        Comment comment = baseMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
        }
        
        // 权限检查：评论者自己 或 业务作者（话题/文章作者）可以删除
        boolean canDelete = false;
        
        // 1. 评论者自己可以删除
        if (userId.equals(comment.getUserId())) {
            canDelete = true;
        }
        
        // 2. 业务作者（话题/文章作者）可以删除
        if (!canDelete) {
            Long bizAuthorId = getBizAuthorId(comment.getBizType(), comment.getBizId());
            if (bizAuthorId != null && userId.equals(bizAuthorId)) {
                canDelete = true;
            }
        }
        
        if (!canDelete) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限删除此评论");
        }
        
        // 逻辑删除
        baseMapper.deleteById(id);
        
        log.info("用户 {} 删除评论成功, commentId: {}", userId, id);
    }
    
    /**
     * 获取业务对象的作者ID
     */
    private Long getBizAuthorId(Integer bizType, Long bizId) {
        try {
            if (bizType == BIZ_TYPE_ARTICLE) {
                Article article = articleMapper.selectById(bizId);
                return article != null ? article.getAuthorId() : null;
            } else if (bizType == BIZ_TYPE_TOPIC) {
                Topic topic = topicMapper.selectById(bizId);
                return topic != null ? topic.getUserId() : null;
            }
        } catch (Exception e) {
            log.warn("获取业务作者ID失败, bizType: {}, bizId: {}", bizType, bizId, e);
        }
        return null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleTop(Long id, Boolean isTop) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        Comment comment = baseMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
        }
        
        // 只有一级评论可以置顶
        if (comment.getParentId() != null && comment.getParentId() > 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "只有一级评论可以置顶");
        }
        
        // 权限检查：只有业务作者（话题/文章作者）可以置顶
        Long bizAuthorId = getBizAuthorId(comment.getBizType(), comment.getBizId());
        if (bizAuthorId == null || !userId.equals(bizAuthorId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只有作者可以置顶评论");
        }
        
        // 更新置顶状态
        Comment updateComment = new Comment();
        updateComment.setId(id);
        updateComment.setIsTop(isTop ? 1 : 0);
        baseMapper.updateById(updateComment);
        
        log.info("用户 {} {} 评论成功, commentId: {}", userId, isTop ? "置顶" : "取消置顶", id);
    }
    
    /**
     * 验证业务对象并获取作者ID
     */
    private Long validateBizAndGetAuthorId(Integer bizType, Long bizId) {
        if (bizType == BIZ_TYPE_ARTICLE) {
            Article article = articleMapper.selectById(bizId);
            if (article == null || article.getStatus() != 1) {
                throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
            }
            return article.getAuthorId();
        } else if (bizType == BIZ_TYPE_TOPIC) {
            Topic topic = topicMapper.selectById(bizId);
            if (topic == null || topic.getStatus() != 1) {
                throw new BusinessException(ResultCode.TOPIC_NOT_FOUND);
            }
            return topic.getUserId();
        }
        throw new BusinessException(ResultCode.PARAM_ERROR, "不支持的业务类型");
    }
    
    /**
     * 转换为响应DTO（包含子评论及总数）
     */
    private CommentResponse toResponseWithChildren(Comment comment, List<Comment> children, Integer childrenCount, Long userId) {
        CommentResponse response = new CommentResponse();
        BeanUtil.copyProperties(comment, response);
        
        // 通过userId查询评论者信息（根据userType区分普通用户和管理员）
        if (comment.getUserId() != null) {
            if (comment.getUserType() != null && comment.getUserType() == 2) {
                Admin admin = adminMapper.selectById(comment.getUserId());
                if (admin != null) {
                    response.setUserNickname(admin.getRealName() != null ? admin.getRealName() : admin.getUsername());
                    response.setUserAvatar(admin.getAvatar());
                }
            } else {
                User commentUser = userMapper.selectById(comment.getUserId());
                if (commentUser != null) {
                    response.setUserNickname(commentUser.getNickname());
                    response.setUserAvatar(commentUser.getAvatar());
                }
            }
        }
        
        // 通过replyUserId动态获取被回复用户昵称
        if (comment.getReplyUserId() != null) {
            // 通过父评论的userType判断被回复用户是普通用户还是管理员
            Comment parentComment = baseMapper.selectById(comment.getParentId());
            if (parentComment != null && parentComment.getUserType() != null && parentComment.getUserType() == 2) {
                Admin replyAdmin = adminMapper.selectById(comment.getReplyUserId());
                if (replyAdmin != null) {
                    response.setReplyUserNickname(replyAdmin.getRealName() != null ? replyAdmin.getRealName() : replyAdmin.getUsername());
                }
            } else {
                User replyUser = userMapper.selectById(comment.getReplyUserId());
                if (replyUser != null) {
                    response.setReplyUserNickname(replyUser.getNickname());
                }
            }
        }
        
        // 解析图片列表
        if (StrUtil.isNotBlank(comment.getImages())) {
            response.setImages(safeParseImageList(comment.getImages()));
        } else {
            response.setImages(Collections.emptyList());
        }
        
        response.setIsAuthor(comment.getIsAuthor() != null && comment.getIsAuthor() == 1);
        response.setIsTop(comment.getIsTop() != null && comment.getIsTop() == 1);
        
        // 查询是否点赞
        if (userId != null) {
            CommentLike commentLike = commentLikeMapper.selectValidByUserAndComment(userId, comment.getId());
            response.setIsLiked(commentLike != null);
        } else {
            response.setIsLiked(false);
        }
        
        // 处理子评论
        if (!children.isEmpty()) {
            response.setChildren(children.stream()
                    .map(child -> toResponse(child, Collections.emptyList(), userId))
                    .collect(Collectors.toList()));
        } else {
            response.setChildren(new ArrayList<>());
        }
        
        // 设置子评论总数
        response.setChildrenCount(childrenCount);
        
        return response;
    }
    
    /**
     * 转换为响应DTO
     */
    private CommentResponse toResponse(Comment comment, List<Comment> children, Long userId) {
        CommentResponse response = new CommentResponse();
        BeanUtil.copyProperties(comment, response);
        
        // 通过userId查询评论者信息（根据userType区分普通用户和管理员）
        if (comment.getUserId() != null) {
            if (comment.getUserType() != null && comment.getUserType() == 2) {
                Admin admin = adminMapper.selectById(comment.getUserId());
                if (admin != null) {
                    response.setUserNickname(admin.getRealName() != null ? admin.getRealName() : admin.getUsername());
                    response.setUserAvatar(admin.getAvatar());
                }
            } else {
                User commentUser = userMapper.selectById(comment.getUserId());
                if (commentUser != null) {
                    response.setUserNickname(commentUser.getNickname());
                    response.setUserAvatar(commentUser.getAvatar());
                }
            }
        }
        
        // 通过replyUserId动态获取被回复用户昵称
        if (comment.getReplyUserId() != null) {
            // 通过父评论的userType判断被回复用户是普通用户还是管理员
            Comment parentComment = baseMapper.selectById(comment.getParentId());
            if (parentComment != null && parentComment.getUserType() != null && parentComment.getUserType() == 2) {
                Admin replyAdmin = adminMapper.selectById(comment.getReplyUserId());
                if (replyAdmin != null) {
                    response.setReplyUserNickname(replyAdmin.getRealName() != null ? replyAdmin.getRealName() : replyAdmin.getUsername());
                }
            } else {
                User replyUser = userMapper.selectById(comment.getReplyUserId());
                if (replyUser != null) {
                    response.setReplyUserNickname(replyUser.getNickname());
                }
            }
        }
        
        // 解析图片列表
        if (StrUtil.isNotBlank(comment.getImages())) {
            response.setImages(safeParseImageList(comment.getImages()));
        } else {
            response.setImages(Collections.emptyList());
        }
        
        response.setIsAuthor(comment.getIsAuthor() != null && comment.getIsAuthor() == 1);
        response.setIsTop(comment.getIsTop() != null && comment.getIsTop() == 1);
        
        // 查询是否点赞
        if (userId != null) {
            CommentLike commentLike = commentLikeMapper.selectValidByUserAndComment(userId, comment.getId());
            response.setIsLiked(commentLike != null);
        } else {
            response.setIsLiked(false);
        }
        
        // 处理子评论
        if (!children.isEmpty()) {
            response.setChildren(children.stream()
                    .map(child -> toResponse(child, Collections.emptyList(), userId))
                    .collect(Collectors.toList()));
            response.setChildrenCount(children.size());
        } else {
            response.setChildren(new ArrayList<>());
            response.setChildrenCount(0);
        }
        
        return response;
    }

    /**
     * 安全解析图片列表，兼容非标准JSON格式
     * 支持：JSON数组 ["url1","url2"]、纯URL字符串、逗号分隔多图
     */
    private List<String> safeParseImageList(String images) {
        if (StrUtil.isBlank(images)) {
            return Collections.emptyList();
        }
        String raw = images.trim();
        try {
            if (raw.startsWith("[")) {
                return JSONUtil.toList(raw, String.class);
            }
            // 兼容纯URL或逗号分隔的多图
            return java.util.Arrays.stream(raw.split(","))
                    .map(String::trim)
                    .filter(StrUtil::isNotBlank)
                    .collect(Collectors.toList());
        } catch (JSONException e) {
            log.warn("解析图片JSON失败，按纯字符串处理: {}", raw);
            return Collections.singletonList(raw);
        }
    }
}
