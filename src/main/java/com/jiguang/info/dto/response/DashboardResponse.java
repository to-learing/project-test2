package com.jiguang.info.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 数据大盘响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class DashboardResponse {
    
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
     * 周数/月份
     */
    private Integer period;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 分类名称
     */
    private String categoryName;
    
    /**
     * 整体趋势 1-大涨 2-上涨 3-持平 4-下跌 5-大跌
     */
    private Integer trend;
    
    /**
     * 趋势文本描述
     */
    private String trendText;
    
    /**
     * 整体涨跌幅（%）
     */
    private BigDecimal overallRatio;
    
    /**
     * 关键数据指标
     */
    private KeyMetrics keyMetrics;
    
    /**
     * 热门品类列表
     */
    private List<HotCategoryItem> hotCategories;
    
    /**
     * 操作建议
     */
    private List<SuggestionItem> suggestions;
    
    /**
     * 关键指标内部类
     */
    @Data
    public static class KeyMetrics {
        /** 销量 */
        private Long salesVolume;
        /** 销量环比 */
        private BigDecimal salesVolumeRatio;
        /** 访问量 */
        private Long visitCount;
        /** 访问量环比 */
        private BigDecimal visitCountRatio;
        /** 转化率 */
        private BigDecimal conversionRate;
        /** 转化率环比 */
        private BigDecimal conversionRateRatio;
        /** 客单价 */
        private BigDecimal avgOrderPrice;
        /** 客单价环比 */
        private BigDecimal avgOrderPriceRatio;
    }
    
    /**
     * 热门品类项内部类
     */
    @Data
    public static class HotCategoryItem {
        /** 排名 */
        private Integer ranking;
        /** 分类ID */
        private Long categoryId;
        /** 分类名称 */
        private String categoryName;
        /** 分类图标 */
        private String categoryIcon;
        /** 涨跌幅 */
        private BigDecimal changeRatio;
    }
    
    /**
     * 操作建议项内部类
     */
    @Data
    public static class SuggestionItem {
        /** 建议类型 1-推荐关注 2-风险提示 */
        private Integer type;
        /** 标题 */
        private String title;
        /** 描述 */
        private String description;
        /** 标签列表 */
        private List<String> tags;
    }
}
