package com.jiguang.info.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.dto.response.FollowListResponse;
import com.jiguang.info.entity.User;
import com.jiguang.info.entity.UserFollow;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.UserFollowMapper;
import com.jiguang.info.mapper.UserMapper;
import com.jiguang.info.service.UserFollowService;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户关注服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements UserFollowService {
    
    private final UserMapper userMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean follow(Long followedUserId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 不能关注自己
        if (userId.equals(followedUserId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不能关注自己");
        }
        
        // 检查被关注的用户是否存在
        User targetUser = userMapper.selectById(followedUserId);
        if (targetUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        
        // 检查是否已关注（包含已逻辑删除的记录）
        UserFollow existingFollow = baseMapper.selectAnyStatus(userId, followedUserId);
        
        if (existingFollow != null) {
            if (existingFollow.getDeleted() == 0) {
                // 已经关注了
                return true;
            }
            // 恢复已删除的关注记录
            baseMapper.restoreFollow(userId, followedUserId);
        } else {
            // 创建新的关注记录
            UserFollow userFollow = new UserFollow();
            userFollow.setUserId(userId);
            userFollow.setFollowedUserId(followedUserId);
            try {
                baseMapper.insert(userFollow);
            } catch (DuplicateKeyException e) {
                // 并发下兜底：唯一键冲突时尝试恢复已删除记录
                log.warn("关注关系插入冲突，尝试恢复逻辑删除记录，userId={}, followedUserId={}", userId, followedUserId);
                baseMapper.restoreFollow(userId, followedUserId);
            }
        }
        
        log.info("用户 {} 关注了用户 {}", userId, followedUserId);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unfollow(Long followedUserId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 查找关注记录
        UserFollow userFollow = baseMapper.selectOne(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getFollowedUserId, followedUserId)
                .eq(UserFollow::getDeleted, 0)
        );
        
        if (userFollow == null) {
            // 本来就没关注
            return true;
        }
        
        // 使用 deleteById 进行逻辑删除（MyBatis-Plus 会自动设置 deleted=1）
        baseMapper.deleteById(userFollow.getId());
        
        log.info("用户 {} 取消关注用户 {}", userId, followedUserId);
        return true;
    }
    
    @Override
    public boolean isFollowing(Long followedUserId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return false;
        }
        return baseMapper.isFollowing(userId, followedUserId);
    }
    
    @Override
    public Map<Long, Boolean> batchCheckFollowing(List<Long> userIds) {
        Long userId = UserContext.getUserId();
        if (userId == null || userIds == null || userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        
        List<Long> followedIds = baseMapper.batchCheckFollowing(userId, userIds);
        Set<Long> followedSet = new HashSet<>(followedIds);
        
        return userIds.stream()
            .collect(Collectors.toMap(
                id -> id,
                followedSet::contains
            ));
    }
    
    @Override
    public FollowListResponse getFollowingList(Long userId, Integer pageNum, Integer pageSize) {
        // 分页查询关注记录
        Page<UserFollow> page = new Page<>(pageNum, pageSize);
        Page<UserFollow> followPage = baseMapper.selectPage(page,
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getUserId, userId)
                .eq(UserFollow::getDeleted, 0)
                .orderByDesc(UserFollow::getCreateTime)
        );
        
        // 获取被关注用户的ID列表
        List<Long> followedUserIds = followPage.getRecords().stream()
            .map(UserFollow::getFollowedUserId)
            .collect(Collectors.toList());
        
        // 查询用户信息
        List<FollowListResponse.FollowUserItem> items = new ArrayList<>();
        if (!followedUserIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(followedUserIds);
            Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
            
            for (Long followedId : followedUserIds) {
                User user = userMap.get(followedId);
                if (user != null) {
                    FollowListResponse.FollowUserItem item = new FollowListResponse.FollowUserItem();
                    item.setId(user.getId());
                    item.setNickname(user.getNickname());
                    item.setAvatar(user.getAvatar());
                    item.setBio(user.getBio());
                    item.setIsMember(user.getIsMember() != null && user.getIsMember() == 1);
                    item.setIsFollowed(true); // 关注列表中的用户都是已关注的
                    items.add(item);
                }
            }
        }
        
        FollowListResponse response = new FollowListResponse();
        response.setRecords(items);
        response.setTotal(followPage.getTotal());
        response.setPageNum(pageNum);
        response.setPageSize(pageSize);
        response.setPages((int) followPage.getPages());
        
        return response;
    }
    
    @Override
    public FollowListResponse getFollowerList(Long userId, Integer pageNum, Integer pageSize) {
        // 分页查询粉丝记录
        Page<UserFollow> page = new Page<>(pageNum, pageSize);
        Page<UserFollow> followPage = baseMapper.selectPage(page,
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowedUserId, userId)
                .eq(UserFollow::getDeleted, 0)
                .orderByDesc(UserFollow::getCreateTime)
        );
        
        // 获取粉丝用户的ID列表
        List<Long> followerIds = followPage.getRecords().stream()
            .map(UserFollow::getUserId)
            .collect(Collectors.toList());
        
        // 查询用户信息
        List<FollowListResponse.FollowUserItem> items = new ArrayList<>();
        if (!followerIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(followerIds);
            Map<Long, User> userMap = users.stream()
                .collect(Collectors.toMap(User::getId, u -> u));
            
            // 检查当前用户是否关注了这些粉丝
            Long currentUserId = UserContext.getUserId();
            Map<Long, Boolean> followingMap = new HashMap<>();
            if (currentUserId != null) {
                List<Long> followedIds = baseMapper.batchCheckFollowing(currentUserId, followerIds);
                followingMap = followerIds.stream()
                    .collect(Collectors.toMap(id -> id, followedIds::contains));
            }
            
            for (Long followerId : followerIds) {
                User user = userMap.get(followerId);
                if (user != null) {
                    FollowListResponse.FollowUserItem item = new FollowListResponse.FollowUserItem();
                    item.setId(user.getId());
                    item.setNickname(user.getNickname());
                    item.setAvatar(user.getAvatar());
                    item.setBio(user.getBio());
                    item.setIsMember(user.getIsMember() != null && user.getIsMember() == 1);
                    item.setIsFollowed(followingMap.getOrDefault(followerId, false));
                    items.add(item);
                }
            }
        }
        
        FollowListResponse response = new FollowListResponse();
        response.setRecords(items);
        response.setTotal(followPage.getTotal());
        response.setPageNum(pageNum);
        response.setPageSize(pageSize);
        response.setPages((int) followPage.getPages());
        
        return response;
    }
    
    @Override
    public int getFollowingCount(Long userId) {
        return baseMapper.countFollowing(userId);
    }
    
    @Override
    public int getFollowerCount(Long userId) {
        return baseMapper.countFollowers(userId);
    }
}
