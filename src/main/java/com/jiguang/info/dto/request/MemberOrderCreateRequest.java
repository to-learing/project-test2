package com.jiguang.info.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建会员订单请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class MemberOrderCreateRequest {
    
    /**
     * 套餐ID
     */
    @NotNull(message = "套餐ID不能为空")
    private Long packageId;
    
    /**
     * 支付方式 1-微信 2-支付宝
     */
    @NotNull(message = "支付方式不能为空")
    private Integer payType;
}
