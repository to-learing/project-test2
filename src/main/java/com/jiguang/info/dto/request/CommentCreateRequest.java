package com.jiguang.info.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

/**
 * 发表评论请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class CommentCreateRequest {
    
    /**
     * 业务类型 1-文章 2-话题
     */
    @NotNull(message = "业务类型不能为空")
    private Integer bizType;
    
    /**
     * 业务ID
     */
    @NotNull(message = "业务ID不能为空")
    private Long bizId;
    
    /**
     * 评论内容
     */
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 500, message = "评论内容最多500个字符")
    private String content;
    
    /**
     * 图片列表（可选）
     */
    @Size(max = 3, message = "最多上传3张图片")
    private List<String> images;
    
    /**
     * 父评论ID（回复评论时使用）
     */
    private Long parentId;
    
    /**
     * 被回复用户ID
     */
    private Long replyUserId;
}
