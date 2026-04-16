package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.dto.response.FollowListResponse;
import com.jiguang.info.entity.UserFollow;

import java.util.List;
import java.util.Map;

/**
 * 用户关注服务接口
 * 
 * @author DewuInfo Team
 */
public interface UserFollowService extends IService<UserFollow> {
    
    /**
     * 关注用户
     * 
     * @param followedUserId 被关注的用户ID
     * @return 是否成功
     */
    boolean follow(Long followedUserId);
    
    /**
     * 取消关注
     * 
     * @param followedUserId 被关注的用户ID
     * @return 是否成功
     */
    boolean unfollow(Long followedUserId);
    
    /**
     * 检查是否已关注
     * 
     * @param followedUserId 被关注的用户ID
     * @return 是否已关注
     */
    boolean isFollowing(Long followedUserId);
    
    /**
     * 批量检查是否已关注
     * 
     * @param userIds 用户ID列表
     * @return 关注状态Map，key为用户ID，value为是否关注
     */
    Map<Long, Boolean> batchCheckFollowing(List<Long> userIds);
    
    /**
     * 获取关注列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 关注列表
     */
    FollowListResponse getFollowingList(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 获取粉丝列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 粉丝列表
     */
    FollowListResponse getFollowerList(Long userId, Integer pageNum, Integer pageSize);
    
    /**
     * 获取用户关注数
     * 
     * @param userId 用户ID
     * @return 关注数
     */
    int getFollowingCount(Long userId);
    
    /**
     * 获取用户粉丝数
     * 
     * @param userId 用户ID
     * @return 粉丝数
     */
    int getFollowerCount(Long userId);
}
