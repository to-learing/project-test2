package com.jiguang.info.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 发布话题请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class TopicCreateRequest {
    
    /**
     * 话题标题
     */
    @NotBlank(message = "标题不能为空")
    @Size(max = 100, message = "标题最多100个字符")
    private String title;
    
    /**
     * 话题内容
     */
    @NotBlank(message = "内容不能为空")
    @Size(max = 1000, message = "内容最多1000个字符")
    private String content;
    
    /**
     * 图片列表
     */
    @Size(max = 9, message = "最多上传9张图片")
    private List<String> images;
    
    /**
     * 话题标签
     */
    @Size(max = 5, message = "最多添加5个标签")
    private List<String> tags;
}
