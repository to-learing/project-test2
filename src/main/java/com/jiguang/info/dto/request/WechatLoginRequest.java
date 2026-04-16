package com.jiguang.info.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 微信登录请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class WechatLoginRequest {
    
    /**
     * 微信登录凭证 code
     */
    @NotBlank(message = "登录凭证不能为空")
    private String code;
    
    /**
     * 用户昵称（可选，用于首次登录设置）
     */
    private String nickname;
    
    /**
     * 用户头像（可选，用于首次登录设置）
     */
    private String avatar;
    
    /**
     * 手机号加密数据（可选）
     */
    private String encryptedData;
    
    /**
     * 加密算法初始向量（可选）
     */
    private String iv;
}
