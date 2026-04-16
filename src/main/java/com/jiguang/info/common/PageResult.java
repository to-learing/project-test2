package com.jiguang.info.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页结果封装类
 * 
 * @param <T> 数据类型
 * @author DewuInfo Team
 */
@Data
public class PageResult<T> implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 当前页码
     */
    private Long current;
    
    /**
     * 每页数量
     */
    private Long size;
    
    /**
     * 总记录数
     */
    private Long total;
    
    /**
     * 总页数
     */
    private Long pages;
    
    /**
     * 数据列表
     */
    private List<T> records;
    
    /**
     * 是否有下一页
     */
    private Boolean hasNext;
    
    /**
     * 是否有上一页
     */
    private Boolean hasPrevious;
    
    public PageResult() {
    }
    
    /**
     * 从 MyBatis-Plus 分页对象转换
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setCurrent(page.getCurrent());
        result.setSize(page.getSize());
        result.setTotal(page.getTotal());
        result.setPages(page.getPages());
        result.setRecords(page.getRecords());
        result.setHasNext(page.getCurrent() < page.getPages());
        result.setHasPrevious(page.getCurrent() > 1);
        return result;
    }
    
    /**
     * 从列表转换（用于内存分页）
     */
    public static <T> PageResult<T> of(List<T> list, long current, long size, long total) {
        PageResult<T> result = new PageResult<>();
        result.setCurrent(current);
        result.setSize(size);
        result.setTotal(total);
        result.setPages((total + size - 1) / size);
        result.setRecords(list);
        result.setHasNext(current < result.getPages());
        result.setHasPrevious(current > 1);
        return result;
    }
    
    /**
     * 空结果
     */
    public static <T> PageResult<T> empty() {
        PageResult<T> result = new PageResult<>();
        result.setCurrent(1L);
        result.setSize(10L);
        result.setTotal(0L);
        result.setPages(0L);
        result.setRecords(Collections.emptyList());
        result.setHasNext(false);
        result.setHasPrevious(false);
        return result;
    }
}
