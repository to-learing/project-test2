package com.jiguang.info.controller;

import com.jiguang.info.common.PageResult;
import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.ArticleQueryRequest;
import com.jiguang.info.dto.response.ArticleDetailResponse;
import com.jiguang.info.dto.response.ArticleListResponse;
import com.jiguang.info.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 文章控制器
 * 处理行业案例、行业趋势、爆款打法等文章接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "文章接口", description = "行业案例、行业趋势、爆款打法")
@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
public class ArticleController {
    
    private final ArticleService articleService;
    
    /**
     * 获取文章列表
     */
    @Operation(summary = "获取文章列表", description = "分页查询文章列表，支持按类型、分类、关键词筛选")
    @GetMapping("/list")
    public Result<PageResult<ArticleListResponse>> getArticleList(ArticleQueryRequest request) {
        PageResult<ArticleListResponse> result = articleService.getArticleList(request);
        return Result.success(result);
    }
    
    /**
     * 获取文章详情
     */
    @Operation(summary = "获取文章详情", description = "根据ID获取文章详情，非会员可能看到截断内容")
    @GetMapping("/detail/{id}")
    public Result<ArticleDetailResponse> getArticleDetail(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        ArticleDetailResponse response = articleService.getArticleDetail(id);
        return Result.success(response);
    }
    
    /**
     * 获取首页推荐文章
     */
    @Operation(summary = "获取首页推荐文章", description = "获取指定类型的首页推荐文章")
    @GetMapping("/home")
    public Result<List<ArticleListResponse>> getHomeArticles(
            @Parameter(description = "文章类型 1-行业案例 2-行业趋势 3-爆款打法，默认1") 
            @RequestParam(defaultValue = "1") Integer articleType,
            @Parameter(description = "数量限制，默认2") 
            @RequestParam(defaultValue = "2") Integer limit) {
        List<ArticleListResponse> list = articleService.getHomeArticles(articleType, limit);
        return Result.success(list);
    }
}
