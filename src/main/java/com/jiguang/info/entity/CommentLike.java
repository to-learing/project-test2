package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论点赞记录实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_comment_like")
public class CommentLike extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 评论ID
     */
    private Long commentId;
}
