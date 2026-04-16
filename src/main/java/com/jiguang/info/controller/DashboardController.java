package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.dto.response.DashboardResponse;
import com.jiguang.info.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.Collections;

/**
 * 数据大盘控制器
 * 处理首页数据展示接口
 *
 * @author DewuInfo Team
 */
@Tag(name = "数据大盘接口", description = "首页数据展示")
@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取数据大盘
     */
    @Operation(summary = "获取数据大盘", description = "获取日报/周报/月报数据")
    @GetMapping
    public Result<DashboardResponse> getDashboard(
            @Parameter(description = "数据类型 1-日报 2-周报 3-月报，默认2")
            @RequestParam(defaultValue = "2") Integer dataType,
            @Parameter(description = "分类ID，不传则查总体数据")
            @RequestParam(required = false) Long categoryId,
            @Parameter(description = "年份，默认当年")
            @RequestParam(required = false) Integer year,
            @Parameter(description = "周数/月份，默认当前")
            @RequestParam(required = false) Integer period) {
        DashboardResponse response = dashboardService.getDashboard(dataType, categoryId, year, period);
        return Result.success(response);
    }

    @Operation(summary = "获取热门分类", description = "获取热门分类数据")
    @GetMapping("/hot-categories")
    public Result<?> getHotCategories() {
        return Result.success(Collections.emptyList());
    }

    @Operation(summary = "获取操作建议", description = "基于数据提供运营建议")
    @GetMapping("/suggestions")
    public Result<?> getSuggestions(
            @Parameter(description = "数据类型 1-日报 2-周报 3-月报，默认2")
            @RequestParam(defaultValue = "2") Integer dataType,
            @Parameter(description = "年份")
            @RequestParam(required = false) Integer year,
            @Parameter(description = "周期：周/月份")
            @RequestParam(required = false) Integer period) {
        return Result.success(Collections.emptyList());
    }

}
