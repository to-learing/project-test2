package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.common.PageResult;
import com.jiguang.info.dto.request.ArticleQueryRequest;
import com.jiguang.info.dto.response.ArticleDetailResponse;
import com.jiguang.info.dto.response.ArticleListResponse;
import com.jiguang.info.entity.Article;

import java.util.List;

/**
 * 文章服务接口
 * 
 * @author DewuInfo Team
 */
public interface ArticleService extends IService<Article> {
    
    /**
     * 分页查询文章列表
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    PageResult<ArticleListResponse> getArticleList(ArticleQueryRequest request);
    
    /**
     * 获取文章详情
     * 
     * @param id 文章ID
     * @return 文章详情
     */
    ArticleDetailResponse getArticleDetail(Long id);
    
    /**
     * 获取首页推荐文章
     * 
     * @param articleType 文章类型
     * @param limit       数量限制
     * @return 文章列表
     */
    List<ArticleListResponse> getHomeArticles(Integer articleType, Integer limit);
    
    /**
     * 增加阅读量
     * 
     * @param id 文章ID
     */
    void incrementViewCount(Long id);
}
