package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.WechatLoginRequest;
import com.jiguang.info.dto.response.LoginResponse;
import com.jiguang.info.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 处理用户登录、刷新令牌等认证相关接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "认证接口", description = "用户登录、刷新令牌等")
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final UserService userService;
    
    /**
     * 微信小程序登录
     */
    @Operation(summary = "微信登录", description = "使用微信小程序登录凭证进行登录")
    @PostMapping("/wechat-login")
    public Result<LoginResponse> wechatLogin(@Valid @RequestBody WechatLoginRequest request) {
        LoginResponse response = userService.wechatLogin(request);
        return Result.success(response);
    }
    
    /**
     * 刷新令牌
     */
    @Operation(summary = "刷新令牌", description = "使用 refresh token 获取新的 access token")
    @PostMapping("/refresh-token")
    public Result<LoginResponse> refreshToken(
            @Parameter(description = "刷新令牌") @RequestBody Map<String, String> requestBody) {
        String refreshToken = requestBody.get("refreshToken");
        LoginResponse response = userService.refreshToken(refreshToken);
        return Result.success(response);
    }
}
