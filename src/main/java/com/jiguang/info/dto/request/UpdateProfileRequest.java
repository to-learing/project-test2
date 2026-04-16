package com.jiguang.info.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 更新用户资料请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class UpdateProfileRequest {
    
    /**
     * 昵称
     */
    @Size(max = 20, message = "昵称最多20个字符")
    private String nickname;
    
    /**
     * 头像URL
     */
    @Size(max = 500, message = "头像URL过长")
    private String avatar;
    
    /**
     * 个人简介
     */
    @Size(max = 200, message = "个人简介最多200个字符")
    private String bio;
    
    /**
     * 性别 0-未知 1-男 2-女
     */
    private Integer gender;
}
