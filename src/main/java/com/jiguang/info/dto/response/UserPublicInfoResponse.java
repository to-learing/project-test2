package com.jiguang.info.dto.response;

import lombok.Data;

/**
 * 用户公开信息响应 DTO
 * 用于展示他人的信息
 * 
 * @author DewuInfo Team
 */
@Data
public class UserPublicInfoResponse {
    
    /**
     * 用户ID
     */
    private Long id;
    
    /**
     * 用户昵称
     */
    private String nickname;
    
    /**
     * 用户头像
     */
    private String avatar;
    
    /**
     * 个人简介
     */
    private String bio;
    
    /**
     * 是否会员
     */
    private Boolean isMember;
    
    /**
     * 关注数
     */
    private Integer followingCount;
    
    /**
     * 粉丝数
     */
    private Integer followerCount;
    
    /**
     * 话题数
     */
    private Integer topicCount;
    
    /**
     * 获赞数
     */
    private Integer likeCount;
    
    /**
     * 当前用户是否已关注该用户
     */
    private Boolean isFollowed;
}
