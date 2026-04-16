package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.dto.response.TopicTagResponse;
import com.jiguang.info.entity.TopicTag;

import java.util.List;

/**
 * 话题标签服务接口
 * 
 * @author DewuInfo Team
 */
public interface TopicTagService extends IService<TopicTag> {
    
    /**
     * 获取话题标签列表
     * 
     * @param keyword 搜索关键词（可选）
     * @param limit 返回数量限制
     * @return 标签列表
     */
    List<TopicTagResponse> getTagList(String keyword, Integer limit);
    
    /**
     * 根据名称获取标签，不存在则创建
     * 
     * @param name 标签名称
     * @return 话题标签
     */
    TopicTag getOrCreateByName(String name);
    
    /**
     * 批量获取或创建标签
     * 
     * @param names 标签名称列表
     * @return 话题标签列表
     */
    List<TopicTag> batchGetOrCreate(List<String> names);
    
    /**
     * 增加标签使用次数
     * 
     * @param tagNames 标签名称列表
     */
    void incrementUseCounts(List<String> tagNames);
}
