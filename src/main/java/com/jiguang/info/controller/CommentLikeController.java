package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.service.CommentLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 评论点赞控制器
 * 
 * @author DewuInfo Team
 */
@Tag(name = "评论点赞接口", description = "评论点赞功能")
@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentLikeController {
    
    private final CommentLikeService commentLikeService;
    
    /**
     * 点赞评论
     */
    @Operation(summary = "点赞评论", description = "对指定评论进行点赞")
    @PostMapping("/{id}/like")
    public Result<Void> like(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentLikeService.like(id);
        return Result.success();
    }
    
    /**
     * 取消点赞评论
     */
    @Operation(summary = "取消点赞评论", description = "取消对指定评论的点赞")
    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentLikeService.unlike(id);
        return Result.success();
    }
    
    /**
     * 检查是否已点赞评论
     */
    @Operation(summary = "检查是否已点赞评论", description = "检查当前用户是否已点赞指定评论")
    @GetMapping("/{id}/like/check")
    public Result<Boolean> checkLiked(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        boolean liked = commentLikeService.isLiked(id);
        return Result.success(liked);
    }
    
    /**
     * 批量检查是否已点赞评论
     */
    @Operation(summary = "批量检查是否已点赞评论", description = "批量检查当前用户对多个评论的点赞状态")
    @PostMapping("/like/batch-check")
    public Result<Map<Long, Boolean>> batchCheckLiked(
            @RequestBody List<Long> commentIds) {
        Map<Long, Boolean> result = commentLikeService.batchCheckLiked(commentIds);
        return Result.success(result);
    }
}
