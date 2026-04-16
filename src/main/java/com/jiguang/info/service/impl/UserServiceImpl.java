package com.jiguang.info.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.config.AppProperties;
import com.jiguang.info.dto.request.UpdateProfileRequest;
import com.jiguang.info.dto.request.WechatLoginRequest;
import com.jiguang.info.dto.response.LoginResponse;
import com.jiguang.info.dto.response.UserInfoResponse;
import com.jiguang.info.dto.response.UserPublicInfoResponse;
import com.jiguang.info.entity.User;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.UserFollowMapper;
import com.jiguang.info.mapper.UserMapper;
import com.jiguang.info.service.UserService;
import com.jiguang.info.util.ContentUtil;
import com.jiguang.info.util.JwtUtil;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 用户服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {
    
    private final AppProperties appProperties;
    private final JwtUtil jwtUtil;
    private final UserFollowMapper userFollowMapper;
    
    /**
     * 微信登录接口地址
     */
    private static final String WECHAT_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public LoginResponse wechatLogin(WechatLoginRequest request) {
        // 1. 调用微信接口获取 openId
        String openId = getWechatOpenId(request.getCode());
        
        // 2. 根据 openId 查找或创建用户
        User user = baseMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getOpenId, openId)
        );
        
        boolean isNewUser = false;
        if (user == null) {
            // 新用户，创建账号
            isNewUser = true;
            user = new User();
            user.setOpenId(openId);
            user.setNickname(StrUtil.isNotBlank(request.getNickname()) ? request.getNickname() : "微信用户");
            user.setAvatar(request.getAvatar());
            user.setIsMember(0);
            user.setMemberLevel(0);
            user.setStatus(1);
            user.setLastLoginTime(LocalDateTime.now());
            baseMapper.insert(user);
            log.info("新用户注册成功, userId: {}, openId: {}", user.getId(), openId);
        } else {
            // 老用户，更新登录时间
            user.setLastLoginTime(LocalDateTime.now());
            // 如果传了昵称和头像，更新用户信息
            if (StrUtil.isNotBlank(request.getNickname())) {
                user.setNickname(request.getNickname());
            }
            if (StrUtil.isNotBlank(request.getAvatar())) {
                user.setAvatar(request.getAvatar());
            }
            baseMapper.updateById(user);
        }
        
        // 3. 生成 JWT 令牌
        String accessToken = jwtUtil.generateAccessToken(user.getId());
        String refreshToken = jwtUtil.generateRefreshToken(user.getId());
        
        // 4. 构建响应
        LoginResponse response = new LoginResponse();
        response.setUserId(user.getId());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        response.setExpiresIn((long) appProperties.getJwt().getAccessTokenExpireHours() * 3600);
        response.setUserInfo(toUserInfoResponse(user));
        
        return response;
    }
    
    /**
     * 调用微信接口获取 OpenID
     */
    private String getWechatOpenId(String code) {
        // 构建请求URL
        String url = WECHAT_LOGIN_URL + "?appid=" + appProperties.getWechat().getAppId()
                + "&secret=" + appProperties.getWechat().getAppSecret()
                + "&js_code=" + code
                + "&grant_type=authorization_code";
        
        try {
            String result = HttpUtil.get(url, 5000);
            log.debug("微信登录返回: {}", result);
            
            JSONObject json = JSONUtil.parseObj(result);
            
            // 检查错误
            if (json.containsKey("errcode") && json.getInt("errcode") != 0) {
                log.error("微信登录失败: errcode={}, errmsg={}", json.getInt("errcode"), json.getStr("errmsg"));
                throw new BusinessException(ResultCode.WECHAT_LOGIN_FAILED);
            }
            
            String openId = json.getStr("openid");
            if (StrUtil.isBlank(openId)) {
                throw new BusinessException(ResultCode.WECHAT_LOGIN_FAILED);
            }
            
            return openId;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("调用微信登录接口异常", e);
            throw new BusinessException(ResultCode.WECHAT_LOGIN_FAILED);
        }
    }
    
    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 验证 refresh token
        if (!jwtUtil.validateToken(refreshToken)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        
        // 检查是否为 refresh token
        String tokenType = jwtUtil.getTokenType(refreshToken);
        if (!JwtUtil.TOKEN_TYPE_REFRESH.equals(tokenType)) {
            throw new BusinessException(ResultCode.TOKEN_INVALID);
        }
        
        // 获取用户ID
        Long userId = jwtUtil.getUserIdFromToken(refreshToken);
        
        // 查询用户
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.USER_DISABLED);
        }
        
        // 生成新令牌
        String newAccessToken = jwtUtil.generateAccessToken(userId);
        String newRefreshToken = jwtUtil.generateRefreshToken(userId);
        
        // 构建响应
        LoginResponse response = new LoginResponse();
        response.setUserId(userId);
        response.setAccessToken(newAccessToken);
        response.setRefreshToken(newRefreshToken);
        response.setExpiresIn((long) appProperties.getJwt().getAccessTokenExpireHours() * 3600);
        response.setUserInfo(toUserInfoResponse(user));
        
        return response;
    }
    
    @Override
    public UserInfoResponse getCurrentUserInfo() {
        User user = UserContext.getUser();
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return toUserInfoResponse(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse updateUserInfo(String nickname, String avatar) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        if (StrUtil.isNotBlank(nickname)) {
            user.setNickname(nickname);
        }
        if (StrUtil.isNotBlank(avatar)) {
            user.setAvatar(avatar);
        }
        
        baseMapper.updateById(user);
        
        // 更新上下文中的用户信息
        UserContext.setUser(user);
        
        return toUserInfoResponse(user);
    }
    
    @Override
    public UserInfoResponse toUserInfoResponse(User user) {
        if (user == null) {
            return null;
        }
        
        UserInfoResponse response = new UserInfoResponse();
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setBio(user.getBio());
        response.setGender(user.getGender());
        
        // 手机号脱敏
        if (StrUtil.isNotBlank(user.getPhone())) {
            response.setPhone(ContentUtil.maskPhone(user.getPhone()));
        }
        
        // 会员信息
        boolean isMember = user.getIsMember() != null && user.getIsMember() == 1;
        // 检查会员是否过期
        if (isMember && user.getMemberExpireTime() != null) {
            if (user.getMemberExpireTime().isBefore(LocalDateTime.now())) {
                isMember = false;
            }
        }
        
        response.setIsMember(isMember);
        response.setMemberLevel(user.getMemberLevel());
        response.setMemberExpireTime(user.getMemberExpireTime());
        
        // 会员等级名称
        if (user.getMemberLevel() != null) {
            response.setMemberLevelName(getMemberLevelName(user.getMemberLevel()));
        }
        
        // 会员剩余天数
        if (isMember && user.getMemberExpireTime() != null) {
            long days = ChronoUnit.DAYS.between(LocalDateTime.now(), user.getMemberExpireTime());
            response.setMemberRemainDays((int) Math.max(0, days));
        } else {
            response.setMemberRemainDays(0);
        }
        
        // 统计信息 - 动态查询
        Long userId = user.getId();
        response.setFollowingCount(userFollowMapper.countFollowing(userId));
        response.setFollowerCount(userFollowMapper.countFollowers(userId));
        response.setTopicCount(baseMapper.countTopics(userId));
        response.setLikeCount(baseMapper.countLikes(userId));
        
        return response;
    }
    
    /**
     * 获取会员等级名称
     */
    private String getMemberLevelName(Integer level) {
        return switch (level) {
            case 1 -> "月度会员";
            case 2 -> "季度会员";
            case 3 -> "年度会员";
            default -> "非会员";
        };
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserInfoResponse updateProfile(UpdateProfileRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        if (StrUtil.isNotBlank(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (StrUtil.isNotBlank(request.getAvatar())) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
        }
        
        baseMapper.updateById(user);
        
        // 更新上下文中的用户信息
        UserContext.setUser(user);
        
        return toUserInfoResponse(user);
    }
    
    @Override
    public UserPublicInfoResponse getUserPublicInfo(Long userId) {
        User user = baseMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        UserPublicInfoResponse response = new UserPublicInfoResponse();
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setBio(user.getBio());
        response.setIsMember(user.getIsMember() != null && user.getIsMember() == 1);
        
        // 统计信息 - 动态查询
        response.setFollowingCount(userFollowMapper.countFollowing(userId));
        response.setFollowerCount(userFollowMapper.countFollowers(userId));
        response.setTopicCount(baseMapper.countTopics(userId));
        response.setLikeCount(baseMapper.countLikes(userId));
        
        // 检查当前用户是否已关注该用户
        Long currentUserId = UserContext.getUserId();
        if (currentUserId != null && !currentUserId.equals(userId)) {
            // 查询关注状态
            response.setIsFollowed(userFollowMapper.isFollowing(currentUserId, userId));
        } else {
            response.setIsFollowed(false);
        }
        
        return response;
    }
}
