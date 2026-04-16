package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.MemberOrderCreateRequest;
import com.jiguang.info.dto.response.MemberPackageResponse;
import com.jiguang.info.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员控制器
 * 处理会员套餐和订单接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "会员接口", description = "会员套餐和订单")
@RestController
@RequestMapping("/member")
@RequiredArgsConstructor
public class MemberController {
    
    private final MemberService memberService;
    
    /**
     * 获取会员套餐列表
     */
    @Operation(summary = "获取会员套餐列表", description = "获取所有可购买的会员套餐")
    @GetMapping("/packages")
    public Result<List<MemberPackageResponse>> getPackageList() {
        List<MemberPackageResponse> list = memberService.getPackageList();
        return Result.success(list);
    }
    
    /**
     * 创建会员订单
     */
    @Operation(summary = "创建会员订单", description = "创建会员订单并获取支付参数")
    @PostMapping("/orders")
    public Result<Map<String, Object>> createOrder(@Valid @RequestBody MemberOrderCreateRequest request) {
        Map<String, Object> result = memberService.createOrder(request);
        return Result.success(result);
    }
    
    /**
     * 支付回调（模拟）
     * 实际项目中需要验证签名等安全措施
     */
    @Operation(summary = "支付回调", description = "支付成功后的回调接口（预留）")
    @PostMapping("/payment/callback")
    public Result<Void> paymentCallback(
            @RequestParam String orderNo,
            @RequestParam String transactionId) {
        memberService.handlePaymentCallback(orderNo, transactionId);
        return Result.success();
    }
}
