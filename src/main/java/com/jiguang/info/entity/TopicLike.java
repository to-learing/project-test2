package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 话题点赞记录实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_topic_like")
public class TopicLike extends BaseEntity {
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 话题ID
     */
    private Long topicId;
}
