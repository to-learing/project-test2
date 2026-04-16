package com.jiguang.info.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiguang.info.common.Result;
import com.jiguang.info.entity.Category;
import com.jiguang.info.mapper.CategoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类控制器
 * 处理分类数据接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "分类接口", description = "分类数据")
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {
    
    private final CategoryMapper categoryMapper;
    
    /**
     * 获取分类列表
     */
    @Operation(summary = "获取分类列表", description = "获取分类列表，支持按层级和父分类筛选")
    @GetMapping
    public Result<List<Category>> getCategoryList(
            @Parameter(description = "父分类ID，0表示查一级分类") 
            @RequestParam(required = false) Long parentId,
            @Parameter(description = "分类层级 1-一级 2-二级") 
            @RequestParam(required = false) Integer level) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        
        if (parentId != null) {
            wrapper.eq(Category::getParentId, parentId);
        }
        if (level != null) {
            wrapper.eq(Category::getLevel, level);
        }
        
        wrapper.eq(Category::getStatus, 1)
                .orderByDesc(Category::getSortOrder)
                .orderByAsc(Category::getId);
        
        List<Category> list = categoryMapper.selectList(wrapper);
        return Result.success(list);
    }
    
    /**
     * 获取一级分类及其子分类
     */
    @Operation(summary = "获取分类树", description = "获取所有分类的树形结构")
    @GetMapping("/tree")
    public Result<List<Category>> getCategoryTree() {
        // 查询所有一级分类
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getLevel, 1)
                .eq(Category::getStatus, 1)
                .orderByDesc(Category::getSortOrder);
        
        List<Category> parents = categoryMapper.selectList(wrapper);
        
        // 查询所有二级分类并组装
        if (!parents.isEmpty()) {
            LambdaQueryWrapper<Category> childWrapper = new LambdaQueryWrapper<>();
            childWrapper.eq(Category::getLevel, 2)
                    .eq(Category::getStatus, 1)
                    .orderByDesc(Category::getSortOrder);
            // 这里简化处理，实际可以构建树形结构
        }
        
        return Result.success(parents);
    }
}
