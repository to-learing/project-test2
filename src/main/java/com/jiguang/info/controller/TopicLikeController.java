package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.service.TopicLikeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 话题点赞控制器
 * 
 * @author DewuInfo Team
 */
@Tag(name = "话题点赞接口", description = "话题点赞功能")
@RestController
@RequestMapping("/topics")
@RequiredArgsConstructor
public class TopicLikeController {
    
    private final TopicLikeService topicLikeService;
    
    /**
     * 点赞话题
     */
    @Operation(summary = "点赞话题", description = "对指定话题进行点赞")
    @PostMapping("/{id}/like")
    public Result<Void> like(
            @Parameter(description = "话题ID") @PathVariable Long id) {
        topicLikeService.like(id);
        return Result.success();
    }
    
    /**
     * 取消点赞话题
     */
    @Operation(summary = "取消点赞话题", description = "取消对指定话题的点赞")
    @DeleteMapping("/{id}/like")
    public Result<Void> unlike(
            @Parameter(description = "话题ID") @PathVariable Long id) {
        topicLikeService.unlike(id);
        return Result.success();
    }
    
    /**
     * 检查是否已点赞话题
     */
    @Operation(summary = "检查是否已点赞话题", description = "检查当前用户是否已点赞指定话题")
    @GetMapping("/{id}/like/check")
    public Result<Boolean> checkLiked(
            @Parameter(description = "话题ID") @PathVariable Long id) {
        boolean liked = topicLikeService.isLiked(id);
        return Result.success(liked);
    }
    
    /**
     * 批量检查是否已点赞话题
     */
    @Operation(summary = "批量检查是否已点赞话题", description = "批量检查当前用户对多个话题的点赞状态")
    @PostMapping("/like/batch-check")
    public Result<Map<Long, Boolean>> batchCheckLiked(
            @RequestBody List<Long> topicIds) {
        Map<Long, Boolean> result = topicLikeService.batchCheckLiked(topicIds);
        return Result.success(result);
    }
}
