package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.dto.response.FollowListResponse;
import com.jiguang.info.service.UserFollowService;
import com.jiguang.info.util.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户关注控制器
 * 处理关注、取消关注、获取关注/粉丝列表等接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "用户关注接口", description = "关注、取消关注、关注/粉丝列表")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserFollowController {
    
    private final UserFollowService userFollowService;
    
    /**
     * 关注用户
     */
    @Operation(summary = "关注用户", description = "关注指定用户")
    @PostMapping("/{userId}/follow")
    public Result<Boolean> follow(
            @Parameter(description = "被关注的用户ID") @PathVariable Long userId) {
        boolean result = userFollowService.follow(userId);
        return Result.success(result);
    }
    
    /**
     * 取消关注用户
     */
    @Operation(summary = "取消关注用户", description = "取消关注指定用户")
    @DeleteMapping("/{userId}/follow")
    public Result<Boolean> unfollow(
            @Parameter(description = "被取消关注的用户ID") @PathVariable Long userId) {
        boolean result = userFollowService.unfollow(userId);
        return Result.success(result);
    }
    
    /**
     * 检查是否已关注
     */
    @Operation(summary = "检查是否已关注", description = "检查当前用户是否已关注指定用户")
    @GetMapping("/{userId}/follow/check")
    public Result<Boolean> checkFollowing(
            @Parameter(description = "被检查的用户ID") @PathVariable Long userId) {
        boolean result = userFollowService.isFollowing(userId);
        return Result.success(result);
    }
    
    /**
     * 批量检查是否已关注
     */
    @Operation(summary = "批量检查是否已关注", description = "批量检查当前用户是否已关注指定用户列表")
    @PostMapping("/follow/batch-check")
    public Result<Map<Long, Boolean>> batchCheckFollowing(
            @RequestBody List<Long> userIds) {
        Map<Long, Boolean> result = userFollowService.batchCheckFollowing(userIds);
        return Result.success(result);
    }
    
    /**
     * 获取我的关注列表
     */
    @Operation(summary = "获取我的关注列表", description = "获取当前用户的关注列表")
    @GetMapping("/following")
    public Result<FollowListResponse> getMyFollowingList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        FollowListResponse response = userFollowService.getFollowingList(userId, pageNum, pageSize);
        return Result.success(response);
    }
    
    /**
     * 获取我的粉丝列表
     */
    @Operation(summary = "获取我的粉丝列表", description = "获取当前用户的粉丝列表")
    @GetMapping("/followers")
    public Result<FollowListResponse> getMyFollowerList(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        Long userId = UserContext.getUserId();
        FollowListResponse response = userFollowService.getFollowerList(userId, pageNum, pageSize);
        return Result.success(response);
    }
    
    /**
     * 获取指定用户的关注列表
     */
    @Operation(summary = "获取用户的关注列表", description = "获取指定用户的关注列表")
    @GetMapping("/{userId}/following")
    public Result<FollowListResponse> getUserFollowingList(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        FollowListResponse response = userFollowService.getFollowingList(userId, pageNum, pageSize);
        return Result.success(response);
    }
    
    /**
     * 获取指定用户的粉丝列表
     */
    @Operation(summary = "获取用户的粉丝列表", description = "获取指定用户的粉丝列表")
    @GetMapping("/{userId}/followers")
    public Result<FollowListResponse> getUserFollowerList(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        FollowListResponse response = userFollowService.getFollowerList(userId, pageNum, pageSize);
        return Result.success(response);
    }
}
