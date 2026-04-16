package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户关注关系实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_user_follow")
public class UserFollow extends BaseEntity {
    
    /**
     * 关注者ID（发起关注的用户）
     */
    private Long userId;
    
    /**
     * 被关注者ID（被关注的用户）
     */
    private Long followedUserId;
}
