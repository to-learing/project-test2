package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 分类实体类
 * 支持大类和二级分类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_category")
public class Category extends BaseEntity {
    
    /**
     * 分类名称
     */
    private String name;
    
    /**
     * 分类图标URL
     */
    private String icon;
    
    /**
     * 父分类ID（0表示一级分类）
     */
    private Long parentId;
    
    /**
     * 分类层级 1-一级 2-二级
     */
    private Integer level;
    
    /**
     * 排序权重（越大越靠前）
     */
    private Integer sortOrder;
    
    /**
     * 状态 0-禁用 1-启用
     */
    private Integer status;
    
    /**
     * 分类编码（唯一标识）
     */
    private String code;
}
