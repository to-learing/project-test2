package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 话题标签实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_topic_tag")
public class TopicTag extends BaseEntity {
    
    /**
     * 标签名称
     */
    private String name;
    
    /**
     * 标签描述
     */
    private String description;
    
    /**
     * 使用次数
     */
    private Long useCount;
    
    /**
     * 是否热门 0-否 1-是
     */
    private Integer isHot;
    
    /**
     * 排序权重(越大越靠前)
     */
    private Integer sortOrder;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}
