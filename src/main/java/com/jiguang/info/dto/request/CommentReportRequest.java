package com.jiguang.info.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 评论举报请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class CommentReportRequest {
    
    /**
     * 评论ID
     */
    @NotNull(message = "评论ID不能为空")
    private Long commentId;
    
    /**
     * 举报原因类型
     * 1-广告骚扰 2-色情低俗 3-暴力敏感 4-违法违规 5-其他
     */
    @NotNull(message = "举报原因类型不能为空")
    private Integer reasonType;
    
    /**
     * 举报原因（详细描述）
     */
    private String reason;
}
