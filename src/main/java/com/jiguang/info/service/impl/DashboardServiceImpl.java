package com.jiguang.info.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiguang.info.dto.response.DashboardResponse;
import com.jiguang.info.entity.Category;
import com.jiguang.info.entity.DashboardData;
import com.jiguang.info.entity.HotCategory;
import com.jiguang.info.entity.OperationSuggestion;
import com.jiguang.info.mapper.CategoryMapper;
import com.jiguang.info.mapper.DashboardDataMapper;
import com.jiguang.info.mapper.HotCategoryMapper;
import com.jiguang.info.mapper.OperationSuggestionMapper;
import com.jiguang.info.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 数据大盘服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {
    
    private final DashboardDataMapper dashboardDataMapper;
    private final HotCategoryMapper hotCategoryMapper;
    private final OperationSuggestionMapper suggestionMapper;
    private final CategoryMapper categoryMapper;
    
    /**
     * 数据类型常量
     */
    private static final int DATA_TYPE_DAILY = 1;
    private static final int DATA_TYPE_WEEKLY = 2;
    private static final int DATA_TYPE_MONTHLY = 3;
    
    @Override
    public DashboardResponse getDashboard(Integer dataType, Long categoryId, Integer year, Integer period) {
        // 默认值处理
        if (dataType == null) {
            dataType = DATA_TYPE_WEEKLY;
        }
        
        LocalDate now = LocalDate.now();
        if (year == null) {
            year = now.getYear();
        }
        if (period == null) {
            if (dataType == DATA_TYPE_WEEKLY) {
                // 获取当前周数
                WeekFields weekFields = WeekFields.of(Locale.CHINA);
                period = now.get(weekFields.weekOfYear());
            } else if (dataType == DATA_TYPE_MONTHLY) {
                period = now.getMonthValue();
            }
        }
        
        DashboardResponse response = new DashboardResponse();
        response.setDataType(dataType);
        response.setYear(year);
        response.setPeriod(period);
        
        // 查询大盘数据
        DashboardData dashboardData = queryDashboardData(dataType, categoryId, year, period);
        if (dashboardData != null) {
            response.setDataDate(dashboardData.getDataDate());
            response.setCategoryId(dashboardData.getCategoryId());
            response.setCategoryName(dashboardData.getCategoryName());
            response.setTrend(dashboardData.getTrend());
            response.setTrendText(getTrendText(dashboardData.getTrend()));
            response.setOverallRatio(dashboardData.getOverallRatio());
            
            // 关键指标
            DashboardResponse.KeyMetrics keyMetrics = new DashboardResponse.KeyMetrics();
            keyMetrics.setSalesVolume(dashboardData.getSalesVolume());
            keyMetrics.setSalesVolumeRatio(dashboardData.getSalesVolumeRatio());
            keyMetrics.setVisitCount(dashboardData.getVisitCount());
            keyMetrics.setVisitCountRatio(dashboardData.getVisitCountRatio());
            keyMetrics.setConversionRate(dashboardData.getConversionRate());
            keyMetrics.setConversionRateRatio(dashboardData.getConversionRateRatio());
            keyMetrics.setAvgOrderPrice(dashboardData.getAvgOrderPrice());
            keyMetrics.setAvgOrderPriceRatio(dashboardData.getAvgOrderPriceRatio());
            response.setKeyMetrics(keyMetrics);
        } else {
            // 如果有分类ID，获取分类名称
            if (categoryId != null) {
                Category category = categoryMapper.selectById(categoryId);
                if (category != null) {
                    response.setCategoryId(categoryId);
                    response.setCategoryName(category.getName());
                }
            }
            response.setKeyMetrics(new DashboardResponse.KeyMetrics());
        }
        
        // 查询热门品类
        List<HotCategory> hotCategories = queryHotCategories(dataType, year, period);
        response.setHotCategories(hotCategories.stream()
                .map(hc -> {
                    DashboardResponse.HotCategoryItem item = new DashboardResponse.HotCategoryItem();
                    item.setRanking(hc.getRanking());
                    item.setCategoryId(hc.getCategoryId());
                    item.setCategoryName(hc.getCategoryName());
                    item.setCategoryIcon(hc.getCategoryIcon());
                    item.setChangeRatio(hc.getChangeRatio());
                    return item;
                })
                .collect(Collectors.toList()));
        
        // 查询操作建议
        List<OperationSuggestion> suggestions = querySuggestions(dataType, categoryId, year, period);
        response.setSuggestions(suggestions.stream()
                .map(s -> {
                    DashboardResponse.SuggestionItem item = new DashboardResponse.SuggestionItem();
                    item.setType(s.getSuggestionType());
                    item.setTitle(s.getTitle());
                    item.setDescription(s.getDescription());
                    if (StrUtil.isNotBlank(s.getTags())) {
                        item.setTags(JSONUtil.toList(s.getTags(), String.class));
                    } else {
                        item.setTags(Collections.emptyList());
                    }
                    return item;
                })
                .collect(Collectors.toList()));
        
        return response;
    }
    
    /**
     * 查询大盘数据
     */
    private DashboardData queryDashboardData(Integer dataType, Long categoryId, Integer year, Integer period) {
        LambdaQueryWrapper<DashboardData> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DashboardData::getDataType, dataType)
                .eq(DashboardData::getYear, year);
        
        if (dataType == DATA_TYPE_WEEKLY) {
            wrapper.eq(DashboardData::getWeek, period);
        } else if (dataType == DATA_TYPE_MONTHLY) {
            wrapper.eq(DashboardData::getMonth, period);
        }
        
        if (categoryId != null) {
            wrapper.eq(DashboardData::getCategoryId, categoryId);
        } else {
            // 默认查询总体数据（categoryId为null或0）
            wrapper.and(w -> w.isNull(DashboardData::getCategoryId).or().eq(DashboardData::getCategoryId, 0));
        }
        
        wrapper.orderByDesc(DashboardData::getDataDate)
                .last("LIMIT 1");
        
        return dashboardDataMapper.selectOne(wrapper);
    }
    
    /**
     * 查询热门品类
     */
    private List<HotCategory> queryHotCategories(Integer dataType, Integer year, Integer period) {
        LambdaQueryWrapper<HotCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(HotCategory::getDataType, dataType)
                .eq(HotCategory::getYear, year);
        
        if (dataType == DATA_TYPE_WEEKLY) {
            wrapper.eq(HotCategory::getWeek, period);
        } else if (dataType == DATA_TYPE_MONTHLY) {
            wrapper.eq(HotCategory::getMonth, period);
        }
        
        wrapper.orderByAsc(HotCategory::getRanking)
                .last("LIMIT 10");
        
        return hotCategoryMapper.selectList(wrapper);
    }
    
    /**
     * 查询操作建议
     */
    private List<OperationSuggestion> querySuggestions(Integer dataType, Long categoryId, Integer year, Integer period) {
        LambdaQueryWrapper<OperationSuggestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OperationSuggestion::getDataType, dataType)
                .eq(OperationSuggestion::getYear, year)
                .eq(OperationSuggestion::getStatus, 1);
        
        if (dataType == DATA_TYPE_WEEKLY) {
            wrapper.eq(OperationSuggestion::getWeek, period);
        }
        
        if (categoryId != null) {
            wrapper.eq(OperationSuggestion::getCategoryId, categoryId);
        }
        
        wrapper.orderByAsc(OperationSuggestion::getSortOrder);
        
        return suggestionMapper.selectList(wrapper);
    }
    
    /**
     * 获取趋势文本
     */
    private String getTrendText(Integer trend) {
        if (trend == null) {
            return "持平";
        }
        return switch (trend) {
            case 1 -> "大涨";
            case 2 -> "上涨";
            case 3 -> "持平";
            case 4 -> "下跌";
            case 5 -> "大跌";
            default -> "持平";
        };
    }
}
