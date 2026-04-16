package com.jiguang.info.service;

import com.jiguang.info.dto.response.DashboardResponse;

/**
 * 数据大盘服务接口
 * 
 * @author DewuInfo Team
 */
public interface DashboardService {
    
    /**
     * 获取数据大盘
     * 
     * @param dataType   数据类型 1-日报 2-周报 3-月报
     * @param categoryId 分类ID（可选）
     * @param year       年份（可选）
     * @param period     周数/月份（可选）
     * @return 数据大盘响应
     */
    DashboardResponse getDashboard(Integer dataType, Long categoryId, Integer year, Integer period);
}
