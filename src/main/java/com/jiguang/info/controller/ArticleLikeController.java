package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.service.ArticleLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 文章点赞控制器
 * 
 * @author DewuInfo Team
 */
@Tag(name = "文章点赞接口", description = "文章点赞功能")
@RestController
@RequestMapping("/articles")
@RequiredArgsConstructor
public class ArticleLikeController {
    
    private final ArticleLikeService articleLikeService;
    
    /**
     * 点赞文章
     */
    @Operation(summary = "点赞文章", description = "对指定文章进行点赞")
    @PostMapping("/{id}/like")
    public Result<Void> like(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        articleLikeService.like(id);
        return Result.success();
    }
    
    /**
     * 取消点赞文章
     */
    @Operation(summary = "取消点赞文章", description = "取消对指定文章的点赞")
    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        articleLikeService.unlike(id);
        return Result.success();
    }
    
    /**
     * 检查是否已点赞文章
     */
    @Operation(summary = "检查是否已点赞文章", description = "检查当前用户是否已点赞指定文章")
    @GetMapping("/{id}/like/check")
    public Result<Boolean> checkLiked(
            @Parameter(description = "文章ID") @PathVariable Long id) {
        boolean liked = articleLikeService.isLiked(id);
        return Result.success(liked);
    }
    
    /**
     * 批量检查是否已点赞文章
     */
    @Operation(summary = "批量检查是否已点赞文章", description = "批量检查当前用户对多篇文章的点赞状态")
    @PostMapping("/like/batch-check")
    public Result<Map<Long, Boolean>> batchCheckLiked(
            @RequestBody List<Long> articleIds) {
        Map<Long, Boolean> result = articleLikeService.batchCheckLiked(articleIds);
        return Result.success(result);
    }
}
