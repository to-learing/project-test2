package com.jiguang.info.controller;

import com.jiguang.info.common.PageResult;
import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.TopicCreateRequest;
import com.jiguang.info.dto.request.TopicQueryRequest;
import com.jiguang.info.dto.response.TopicDetailResponse;
import com.jiguang.info.dto.response.TopicListResponse;
import com.jiguang.info.dto.response.TopicTagResponse;
import com.jiguang.info.service.TopicService;
import com.jiguang.info.service.TopicTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 话题控制器
 * 处理话题广场相关接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "话题接口", description = "话题广场功能")
@RestController
@RequestMapping("/topics")
@RequiredArgsConstructor
public class TopicController {
    
    private final TopicService topicService;
    private final TopicTagService topicTagService;
    
    /**
     * 获取话题列表
     */
    @Operation(summary = "获取话题列表", description = "分页查询话题列表，支持关键词搜索和标签筛选")
    @GetMapping("/list")
    public Result<PageResult<TopicListResponse>> getTopicList(TopicQueryRequest request) {
        PageResult<TopicListResponse> result = topicService.getTopicList(request);
        return Result.success(result);
    }
    
    /**
     * 获取话题详情
     */
    @Operation(summary = "获取话题详情", description = "根据ID获取话题详情")
    @GetMapping("/detail/{id}")
    public Result<TopicDetailResponse> getTopicDetail(
            @Parameter(description = "话题ID") @PathVariable Long id) {
        TopicDetailResponse response = topicService.getTopicDetail(id);
        return Result.success(response);
    }
    
    /**
     * 获取我的话题列表
     */
    @Operation(summary = "获取我的话题列表", description = "获取当前登录用户发布的话题列表")
    @GetMapping("/mine")
    public Result<PageResult<TopicListResponse>> getMyTopics(TopicQueryRequest request) {
        PageResult<TopicListResponse> result = topicService.getMyTopics(request);
        return Result.success(result);
    }
    
    /**
     * 发布话题
     */
    @Operation(summary = "发布话题", description = "发布新话题，需要登录")
    @PostMapping
    public Result<Long> createTopic(@Valid @RequestBody TopicCreateRequest request) {
        Long topicId = topicService.createTopic(request);
        return Result.success("发布成功", topicId);
    }
    
    /**
     * 删除话题
     */
    @Operation(summary = "删除话题", description = "删除自己发布的话题")
    @DeleteMapping("/{id}")
    public Result<Void> deleteTopic(
            @Parameter(description = "话题ID") @PathVariable Long id) {
        topicService.deleteTopic(id);
        return Result.success();
    }
    
    /**
     * 获取热门话题标签
     */
    @Operation(summary = "获取热门话题标签", description = "获取话题标签列表，支持关键词搜索")
    @GetMapping("/tags")
    public Result<List<TopicTagResponse>> getHotTags(
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "返回数量限制") @RequestParam(required = false, defaultValue = "20") Integer limit) {
        List<TopicTagResponse> tags = topicTagService.getTagList(keyword, limit);
        return Result.success(tags);
    }
}
