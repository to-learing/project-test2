package com.jiguang.info.service;

import com.jiguang.info.dto.request.MemberOrderCreateRequest;
import com.jiguang.info.dto.response.MemberPackageResponse;

import java.util.List;
import java.util.Map;

/**
 * 会员服务接口
 * 
 * @author DewuInfo Team
 */
public interface MemberService {
    
    /**
     * 获取会员套餐列表
     * 
     * @return 套餐列表
     */
    List<MemberPackageResponse> getPackageList();
    
    /**
     * 创建会员订单
     * 
     * @param request 创建订单请求
     * @return 订单信息（包含预支付参数）
     */
    Map<String, Object> createOrder(MemberOrderCreateRequest request);
    
    /**
     * 支付回调处理
     * 
     * @param orderNo       订单号
     * @param transactionId 第三方支付流水号
     */
    void handlePaymentCallback(String orderNo, String transactionId);
}
