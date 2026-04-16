package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.UpdateProfileRequest;
import com.jiguang.info.dto.response.UserInfoResponse;
import com.jiguang.info.dto.response.UserPublicInfoResponse;
import com.jiguang.info.service.UserFollowService;
import com.jiguang.info.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户控制器
 * 处理用户信息相关接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "用户接口", description = "用户信息管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    private final UserFollowService userFollowService;
    
    /**
     * 获取当前用户信息
     */
    @Operation(summary = "获取当前用户信息", description = "获取已登录用户的详细信息")
    @GetMapping("/info")
    public Result<UserInfoResponse> getCurrentUserInfo() {
        UserInfoResponse response = userService.getCurrentUserInfo();
        return Result.success(response);
    }
    
    /**
     * 更新用户信息（旧接口，兼容）
     */
    @Operation(summary = "更新用户信息", description = "更新当前用户的昵称和头像")
    @PutMapping("/info")
    public Result<UserInfoResponse> updateUserInfo(
            @Parameter(description = "昵称") @RequestParam(required = false) String nickname,
            @Parameter(description = "头像URL") @RequestParam(required = false) String avatar) {
        UserInfoResponse response = userService.updateUserInfo(nickname, avatar);
        return Result.success(response);
    }
    
    /**
     * 更新用户资料
     */
    @Operation(summary = "更新用户资料", description = "更新当前用户的个人资料（昵称、头像、简介等）")
    @PutMapping("/profile")
    public Result<UserInfoResponse> updateProfile(@Valid @RequestBody UpdateProfileRequest request) {
        UserInfoResponse response = userService.updateProfile(request);
        return Result.success(response);
    }
    
    /**
     * 获取指定用户的公开信息
     */
    @Operation(summary = "获取用户公开信息", description = "获取指定用户的公开信息")
    @GetMapping("/{userId}/profile")
    public Result<UserPublicInfoResponse> getUserPublicInfo(
            @Parameter(description = "用户ID") @PathVariable Long userId) {
        UserPublicInfoResponse response = userService.getUserPublicInfo(userId);
        // 查询关注状态
        response.setIsFollowed(userFollowService.isFollowing(userId));
        return Result.success(response);
    }
}
