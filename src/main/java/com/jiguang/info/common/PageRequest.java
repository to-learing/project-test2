package com.jiguang.info.common;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 分页查询基础请求类
 * 
 * @author DewuInfo Team
 */
@Data
public class PageRequest implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 当前页码（page number），默认1
     */
    @Min(value = 1, message = "页码最小为1")
    private Long pageNum = 1L;

    /**
     * 每页数量（page size），默认10
     */
    @Min(value = 1, message = "每页数量最小为1")
    @Max(value = 100, message = "每页数量最大为100")
    private Long pageSize = 10L;

    /**
     * 排序字段
     */
    private String sortField;
    
    /**
     * 排序方式 asc/desc
     */
    private String sortOrder;
    
    /**
     * 获取偏移量
     */
    public Long getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
