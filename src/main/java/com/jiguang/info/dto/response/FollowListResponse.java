package com.jiguang.info.dto.response;

import lombok.Data;

import java.util.List;

/**
 * 关注/粉丝列表响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class FollowListResponse {
    
    /**
     * 关注/粉丝列表
     */
    private List<FollowUserItem> records;
    
    /**
     * 总数
     */
    private Long total;
    
    /**
     * 当前页
     */
    private Integer pageNum;
    
    /**
     * 每页大小
     */
    private Integer pageSize;
    
    /**
     * 总页数
     */
    private Integer pages;
    
    /**
     * 关注列表项
     */
    @Data
    public static class FollowUserItem {
        /**
         * 用户ID
         */
        private Long id;
        
        /**
         * 昵称
         */
        private String nickname;
        
        /**
         * 头像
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
         * 是否已关注（用于粉丝列表显示"回关"按钮）
         */
        private Boolean isFollowed;
    }
}
