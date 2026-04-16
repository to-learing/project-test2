package com.jiguang.info.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.dto.response.TopicTagResponse;
import com.jiguang.info.entity.TopicTag;
import com.jiguang.info.mapper.TopicTagMapper;
import com.jiguang.info.service.TopicTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 话题标签服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TopicTagServiceImpl extends ServiceImpl<TopicTagMapper, TopicTag> implements TopicTagService {
    
    @Override
    public List<TopicTagResponse> getTagList(String keyword, Integer limit) {
        int tagLimit = (limit != null && limit > 0) ? limit : 20;
        
        LambdaQueryWrapper<TopicTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TopicTag::getStatus, 1);
        
        // 关键词搜索
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.like(TopicTag::getName, keyword);
        }
        
        // 排序：先按热门、再按排序权重、最后按使用次数
        wrapper.orderByDesc(TopicTag::getIsHot)
               .orderByDesc(TopicTag::getSortOrder)
               .orderByDesc(TopicTag::getUseCount);
        
        wrapper.last("LIMIT " + tagLimit);
        
        List<TopicTag> tags = baseMapper.selectList(wrapper);
        
        return tags.stream()
                .map(tag -> new TopicTagResponse(tag.getName(), tag.getUseCount()))
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TopicTag getOrCreateByName(String name) {
        if (StrUtil.isBlank(name)) {
            return null;
        }
        
        String trimmedName = name.trim();
        
        // 查询是否已存在
        LambdaQueryWrapper<TopicTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TopicTag::getName, trimmedName);
        TopicTag existingTag = baseMapper.selectOne(wrapper);
        
        if (existingTag != null) {
            return existingTag;
        }
        
        // 不存在则创建新标签
        TopicTag newTag = new TopicTag();
        newTag.setName(trimmedName);
        newTag.setUseCount(0L);
        newTag.setIsHot(0);
        newTag.setSortOrder(0);
        newTag.setStatus(1);
        
        baseMapper.insert(newTag);
        log.info("创建新话题标签: {}", trimmedName);
        
        return newTag;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<TopicTag> batchGetOrCreate(List<String> names) {
        if (names == null || names.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 去重并清理空白
        List<String> cleanedNames = names.stream()
                .filter(StrUtil::isNotBlank)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());
        
        if (cleanedNames.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 查询已存在的标签
        LambdaQueryWrapper<TopicTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(TopicTag::getName, cleanedNames);
        List<TopicTag> existingTags = baseMapper.selectList(wrapper);
        
        // 找出已存在的标签名称
        Map<String, TopicTag> existingTagMap = existingTags.stream()
                .collect(Collectors.toMap(TopicTag::getName, tag -> tag));
        
        List<TopicTag> result = new ArrayList<>();
        
        for (String tagName : cleanedNames) {
            if (existingTagMap.containsKey(tagName)) {
                result.add(existingTagMap.get(tagName));
            } else {
                // 创建新标签
                TopicTag newTag = new TopicTag();
                newTag.setName(tagName);
                newTag.setUseCount(0L);
                newTag.setIsHot(0);
                newTag.setSortOrder(0);
                newTag.setStatus(1);
                
                baseMapper.insert(newTag);
                result.add(newTag);
                log.info("创建新话题标签: {}", tagName);
            }
        }
        
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void incrementUseCounts(List<String> tagNames) {
        if (tagNames == null || tagNames.isEmpty()) {
            return;
        }
        
        List<String> cleanedNames = tagNames.stream()
                .filter(StrUtil::isNotBlank)
                .map(String::trim)
                .distinct()
                .collect(Collectors.toList());
        
        if (!cleanedNames.isEmpty()) {
            baseMapper.batchIncrementUseCount(cleanedNames);
        }
    }
}
