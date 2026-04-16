package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 热门品类数据实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_hot_category")
public class HotCategory extends BaseEntity {
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 分类图标
     */
    private String categoryIcon;
    
    /**
     * 数据日期
     */
    private LocalDate dataDate;
    
    /**
     * 数据类型 1-日报 2-周报 3-月报
     */
    private Integer dataType;
    
    /**
     * 排名
     */
    private Integer ranking;
    
    /**
     * 销量
     */
    private Long salesVolume;
    
    /**
     * 涨跌幅（%）
     */
    private BigDecimal changeRatio;
    
    /**
     * 年份
     */
    private Integer year;
    
    /**
     * 周数
     */
    private Integer week;
    
    /**
     * 月份
     */
    private Integer month;
}
