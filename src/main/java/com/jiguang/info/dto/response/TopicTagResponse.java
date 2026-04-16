package com.jiguang.info.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 话题标签响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "话题标签信息")
public class TopicTagResponse {
    
    @Schema(description = "标签名称")
    private String name;
    
    @Schema(description = "使用次数")
    private Long count;
}
