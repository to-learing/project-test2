package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 数据大盘实体类
 * 存储每日/周/月的统计数据
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_dashboard_data")
public class DashboardData extends BaseEntity {
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称（冗余）
     */
    private String categoryName;
    
    /**
     * 数据日期
     */
    private LocalDate dataDate;
    
    /**
     * 数据类型 1-日报 2-周报 3-月报
     */
    private Integer dataType;
    
    /**
     * 年份
     */
    private Integer year;
    
    /**
     * 周数（周报使用）
     */
    private Integer week;
    
    /**
     * 月份（月报使用）
     */
    private Integer month;
    
    /**
     * 销量
     */
    private Long salesVolume;
    
    /**
     * 销量环比增长率（%）
     */
    private BigDecimal salesVolumeRatio;
    
    /**
     * 访问量
     */
    private Long visitCount;
    
    /**
     * 访问量环比增长率（%）
     */
    private BigDecimal visitCountRatio;
    
    /**
     * 转化率（%）
     */
    private BigDecimal conversionRate;
    
    /**
     * 转化率环比增长率（%）
     */
    private BigDecimal conversionRateRatio;
    
    /**
     * 客单价（元）
     */
    private BigDecimal avgOrderPrice;
    
    /**
     * 客单价环比增长率（%）
     */
    private BigDecimal avgOrderPriceRatio;
    
    /**
     * 整体趋势 1-大涨 2-上涨 3-持平 4-下跌 5-大跌
     */
    private Integer trend;
    
    /**
     * 整体涨跌幅（%）
     */
    private BigDecimal overallRatio;
    
    /**
     * 扩展数据（JSON格式，存储其他指标）
     */
    private String extData;
}
