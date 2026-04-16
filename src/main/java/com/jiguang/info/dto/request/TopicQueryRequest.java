package com.jiguang.info.dto.request;

import com.jiguang.info.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 话题查询请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TopicQueryRequest extends PageRequest {
    
    /**
     * 搜索关键词
     */
    private String keyword;
    
    /**
     * 标签筛选
     */
    private String tag;
    
    /**
     * 用户ID（查看某用户的话题）
     */
    private Long userId;
    
    /**
     * 是否只看精华
     */
    private Boolean isFeatured;
    
    /**
     * 排序方式：recommend-推荐(按最新), latest-最新, hot-热门
     */
    private String sortBy;
    
    /**
     * 是否只看关注的用户的话题
     */
    private Boolean followingOnly;
}
