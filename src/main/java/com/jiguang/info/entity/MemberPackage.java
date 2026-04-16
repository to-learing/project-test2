package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 会员套餐实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_package")
public class MemberPackage extends BaseEntity {
    
    /**
     * 套餐名称
     */
    private String name;
    
    /**
     * 套餐描述
     */
    private String description;
    
    /**
     * 原价（元）
     */
    private BigDecimal originalPrice;
    
    /**
     * 现价（元）
     */
    private BigDecimal currentPrice;
    
    /**
     * 有效天数
     */
    private Integer validDays;
    
    /**
     * 会员等级 1-月度 2-季度 3-年度
     */
    private Integer memberLevel;
    
    /**
     * 排序权重（越大越靠前）
     */
    private Integer sortOrder;
    
    /**
     * 状态 0-下架 1-上架
     */
    private Integer status;
    
    /**
     * 标签（如：推荐、热门）
     */
    private String tag;
    
    /**
     * 权益说明（JSON格式）
     */
    private String benefits;
}
