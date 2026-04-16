package com.jiguang.info.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class UserInfoResponse {
    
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
     * 手机号（脱敏）
     */
    private String phone;
    
    /**
     * 性别 0-未知 1-男 2-女
     */
    private Integer gender;
    
    /**
     * 是否会员
     */
    private Boolean isMember;
    
    /**
     * 会员等级 0-非会员 1-月度 2-季度 3-年度
     */
    private Integer memberLevel;
    
    /**
     * 会员等级名称
     */
    private String memberLevelName;
    
    /**
     * 会员到期时间
     */
    private LocalDateTime memberExpireTime;
    
    /**
     * 会员剩余天数
     */
    private Integer memberRemainDays;
    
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
}
