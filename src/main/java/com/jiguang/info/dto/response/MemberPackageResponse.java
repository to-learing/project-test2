package com.jiguang.info.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 会员套餐响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class MemberPackageResponse {
    
    /**
     * 套餐ID
     */
    private Long id;
    
    /**
     * 套餐名称
     */
    private String name;
    
    /**
     * 套餐描述
     */
    private String description;
    
    /**
     * 原价
     */
    private BigDecimal originalPrice;
    
    /**
     * 现价
     */
    private BigDecimal currentPrice;
    
    /**
     * 有效天数
     */
    private Integer validDays;
    
    /**
     * 会员等级
     */
    private Integer memberLevel;
    
    /**
     * 标签（如：推荐、热门）
     */
    private String tag;
    
    /**
     * 权益说明
     */
    private List<String> benefits;
    
    /**
     * 是否推荐
     */
    private Boolean isRecommend;
}
