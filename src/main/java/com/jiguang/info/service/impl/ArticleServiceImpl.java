package com.jiguang.info.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.common.PageResult;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.config.AppProperties;
import com.jiguang.info.dto.request.ArticleQueryRequest;
import com.jiguang.info.dto.response.ArticleDetailResponse;
import com.jiguang.info.dto.response.ArticleListResponse;
import com.jiguang.info.entity.Article;
import com.jiguang.info.entity.Admin;
import com.jiguang.info.entity.ArticleLike;
import com.jiguang.info.entity.Category;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.AdminMapper;
import com.jiguang.info.mapper.ArticleLikeMapper;
import com.jiguang.info.mapper.ArticleMapper;
import com.jiguang.info.mapper.CategoryMapper;
import com.jiguang.info.service.ArticleService;
import com.jiguang.info.util.ContentUtil;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 文章服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl extends ServiceImpl<ArticleMapper, Article> implements ArticleService {
    
    private final ArticleLikeMapper articleLikeMapper;
    private final CategoryMapper categoryMapper;
    private final AdminMapper adminMapper;
    private final AppProperties appProperties;
    private final RedisTemplate<String, Object> redisTemplate;
    
    /**
     * 阅读量防刷 Redis Key 前缀
     */
    private static final String VIEW_LIMIT_PREFIX = "article:view:";
    
    @Override
    public PageResult<ArticleListResponse> getArticleList(ArticleQueryRequest request) {
        // 构建查询条件
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        
        // 文章类型筛选
        if (request.getArticleType() != null) {
            wrapper.eq(Article::getArticleType, request.getArticleType());
        }
        
        // 分类筛选
        if (request.getCategoryId() != null) {
            wrapper.eq(Article::getCategoryId, request.getCategoryId());
        }
        
        // 关键词搜索
        if (StrUtil.isNotBlank(request.getKeyword())) {
            wrapper.and(w -> w
                    .like(Article::getTitle, request.getKeyword())
                    .or()
                    .like(Article::getKeywords, request.getKeyword())
            );
        }
        
        // 只看推荐
        if (Boolean.TRUE.equals(request.getIsRecommend())) {
            wrapper.eq(Article::getIsRecommend, 1);
        }
        
        // 已发布状态
        wrapper.eq(Article::getStatus, 1);
        
        // 排序：置顶优先，然后按排序权重和创建时间
        wrapper.orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getSortOrder)
                .orderByDesc(Article::getCreateTime);
        
        // 分页查询
        Page<Article> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Article> resultPage = baseMapper.selectPage(page, wrapper);
        
        // 转换为响应DTO
        List<ArticleListResponse> records = resultPage.getRecords().stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());
        
        return PageResult.of(records, resultPage.getCurrent(), resultPage.getSize(), resultPage.getTotal());
    }
    
    @Override
    public ArticleDetailResponse getArticleDetail(Long id) {
        // 查询文章
        Article article = baseMapper.selectById(id);
        if (article == null || article.getStatus() != 1) {
            throw new BusinessException(ResultCode.ARTICLE_NOT_FOUND);
        }
        
        // 异步增加阅读量
        incrementViewCount(id);
        
        // 转换为响应DTO
        ArticleDetailResponse response = new ArticleDetailResponse();
        BeanUtil.copyProperties(article, response);
        
        // 获取分类名称
        if (article.getCategoryId() != null) {
            Category category = categoryMapper.selectById(article.getCategoryId());
            if (category != null) {
                response.setCategoryName(category.getName());
            }
        }

        // 根据 authorId 从 sys_admin 表获取作者信息
        if (article.getAuthorId() != null) {
            Admin admin = adminMapper.selectById(article.getAuthorId());
            if (admin != null) {
                response.setAuthorName(admin.getUsername());
                response.setAuthorAvatar(admin.getAvatar());
            }
        }
        
        // 判断是否需要截断内容
        boolean isMember = UserContext.isMember();
        boolean isMemberOnly = article.getIsMemberOnly() != null && article.getIsMemberOnly() == 1;
        
        if (isMemberOnly && !isMember) {
            // 非会员且文章仅会员可见，截断内容
            int freeLength = appProperties.getContent().getFreeContentLength();
            // 使用智能截断保留格式
            response.setContent(ContentUtil.truncateHtmlSmart(article.getContent(), freeLength));
            response.setIsTruncated(true);
        } else {
            response.setContent(article.getContent());
            response.setIsTruncated(false);
        }
        
        response.setIsMemberOnly(isMemberOnly);
        
        // 查询当前用户是否点赞
        Long userId = UserContext.getUserId();
        if (userId != null) {
            ArticleLike articleLike = articleLikeMapper.selectValidByUserAndArticle(userId, id);
            response.setIsLiked(articleLike != null);
        } else {
            response.setIsLiked(false);
        }
        
        response.setIsFavorited(false); // 收藏功能预留
        
        return response;
    }
    
    @Override
    public List<ArticleListResponse> getHomeArticles(Integer articleType, Integer limit) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Article::getArticleType, articleType)
                .eq(Article::getStatus, 1)
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getSortOrder)
                .orderByDesc(Article::getCreateTime)
                .last("LIMIT " + limit);
        
        List<Article> articles = baseMapper.selectList(wrapper);
        return articles.stream()
                .map(this::toListResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    public void incrementViewCount(Long id) {
        // 防刷：同一用户/IP 5分钟内只计一次
        Long userId = UserContext.getUserId();
        String key = VIEW_LIMIT_PREFIX + id + ":" + (userId != null ? userId : "anonymous");
        
        Boolean exists = redisTemplate.hasKey(key);
        if (Boolean.TRUE.equals(exists)) {
            // 5分钟内已浏览过，不重复计数
            return;
        }
        
        // 设置标记，5分钟过期
        redisTemplate.opsForValue().set(key, "1", 5, TimeUnit.MINUTES);
        
        // 增加阅读量
        baseMapper.incrementViewCount(id);
    }
    
    /**
     * 转换为列表响应DTO
     */
    private ArticleListResponse toListResponse(Article article) {
        ArticleListResponse response = new ArticleListResponse();
        BeanUtil.copyProperties(article, response);
        response.setIsRecommend(article.getIsRecommend() != null && article.getIsRecommend() == 1);
        response.setIsMemberOnly(article.getIsMemberOnly() != null && article.getIsMemberOnly() == 1);
        // 根据 authorId 从 sys_admin 表获取作者信息
        if (article.getAuthorId() != null) {
            Admin admin = adminMapper.selectById(article.getAuthorId());
            if (admin != null) {
                response.setAuthorName(admin.getUsername());
                response.setAuthorAvatar(admin.getAvatar());
            }
        }
        return response;
    }
}
