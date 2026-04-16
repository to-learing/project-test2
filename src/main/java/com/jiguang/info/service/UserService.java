package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.dto.request.UpdateProfileRequest;
import com.jiguang.info.dto.request.WechatLoginRequest;
import com.jiguang.info.dto.response.LoginResponse;
import com.jiguang.info.dto.response.UserInfoResponse;
import com.jiguang.info.dto.response.UserPublicInfoResponse;
import com.jiguang.info.entity.User;

/**
 * 用户服务接口
 * 
 * @author DewuInfo Team
 */
public interface UserService extends IService<User> {
    
    /**
     * 微信登录
     * 
     * @param request 登录请求
     * @return 登录响应
     */
    LoginResponse wechatLogin(WechatLoginRequest request);
    
    /**
     * 刷新令牌
     * 
     * @param refreshToken 刷新令牌
     * @return 登录响应
     */
    LoginResponse refreshToken(String refreshToken);
    
    /**
     * 获取当前用户信息
     * 
     * @return 用户信息
     */
    UserInfoResponse getCurrentUserInfo();
    
    /**
     * 更新用户信息（旧接口，兼容）
     * 
     * @param nickname 昵称
     * @param avatar   头像
     * @return 更新后的用户信息
     */
    UserInfoResponse updateUserInfo(String nickname, String avatar);
    
    /**
     * 更新用户资料
     * 
     * @param request 更新请求
     * @return 更新后的用户信息
     */
    UserInfoResponse updateProfile(UpdateProfileRequest request);
    
    /**
     * 获取指定用户的公开信息
     * 
     * @param userId 用户ID
     * @return 用户公开信息
     */
    UserPublicInfoResponse getUserPublicInfo(Long userId);
    
    /**
     * 转换为用户信息响应DTO
     * 
     * @param user 用户实体
     * @return 用户信息响应
     */
    UserInfoResponse toUserInfoResponse(User user);
}
