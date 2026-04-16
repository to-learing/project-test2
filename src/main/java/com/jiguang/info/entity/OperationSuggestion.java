package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * 操作建议实体类
 * 存储本周操作建议数据
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_operation_suggestion")
public class OperationSuggestion extends BaseEntity {
    
    /**
     * 建议类型 1-推荐关注 2-风险提示
     */
    private Integer suggestionType;
    
    /**
     * 标题
     */
    private String title;
    
    /**
     * 详细描述
     */
    private String description;
    
    /**
     * 标签列表（JSON数组）
     */
    private String tags;
    
    /**
     * 分类ID
     */
    private Long categoryId;
    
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
     * 周数
     */
    private Integer week;
    
    /**
     * 排序权重
     */
    private Integer sortOrder;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
}
