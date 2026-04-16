package com.jiguang.info.dto.request;

import com.jiguang.info.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文章查询请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ArticleQueryRequest extends PageRequest {
    
    /**
     * 文章类型 1-行业案例 2-行业趋势 3-爆款打法
     */
    private Integer articleType;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 搜索关键词
     */
    private String keyword;
    
    /**
     * 是否只看推荐
     */
    private Boolean isRecommend;
}
