package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.common.PageResult;
import com.jiguang.info.dto.request.TopicCreateRequest;
import com.jiguang.info.dto.request.TopicQueryRequest;
import com.jiguang.info.dto.response.TopicDetailResponse;
import com.jiguang.info.dto.response.TopicListResponse;
import com.jiguang.info.entity.Topic;

/**
 * 话题服务接口
 * 
 * @author DewuInfo Team
 */
public interface TopicService extends IService<Topic> {
    
    /**
     * 分页查询话题列表
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    PageResult<TopicListResponse> getTopicList(TopicQueryRequest request);
    
    /**
     * 获取话题详情
     * 
     * @param id 话题ID
     * @return 话题详情
     */
    TopicDetailResponse getTopicDetail(Long id);
    
    /**
     * 发布话题
     * 
     * @param request 话题内容
     * @return 话题ID
     */
    Long createTopic(TopicCreateRequest request);
    
    /**
     * 删除话题（仅作者可删除）
     * 
     * @param id 话题ID
     */
    void deleteTopic(Long id);
    
    /**
     * 获取我的话题列表
     * 
     * @param request 查询条件
     * @return 分页结果
     */
    PageResult<TopicListResponse> getMyTopics(TopicQueryRequest request);

}
