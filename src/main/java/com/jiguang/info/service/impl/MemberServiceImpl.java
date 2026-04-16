package com.jiguang.info.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.dto.request.MemberOrderCreateRequest;
import com.jiguang.info.dto.response.MemberPackageResponse;
import com.jiguang.info.entity.MemberOrder;
import com.jiguang.info.entity.MemberPackage;
import com.jiguang.info.entity.User;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.MemberOrderMapper;
import com.jiguang.info.mapper.MemberPackageMapper;
import com.jiguang.info.mapper.UserMapper;
import com.jiguang.info.service.MemberService;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 会员服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl implements MemberService {
    
    private final MemberPackageMapper packageMapper;
    private final MemberOrderMapper orderMapper;
    private final UserMapper userMapper;
    
    @Override
    public List<MemberPackageResponse> getPackageList() {
        LambdaQueryWrapper<MemberPackage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberPackage::getStatus, 1)
                .orderByDesc(MemberPackage::getSortOrder);
        
        List<MemberPackage> packages = packageMapper.selectList(wrapper);
        
        return packages.stream()
                .map(this::toPackageResponse)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(MemberOrderCreateRequest request) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 查询套餐
        MemberPackage memberPackage = packageMapper.selectById(request.getPackageId());
        if (memberPackage == null || memberPackage.getStatus() != 1) {
            throw new BusinessException("套餐不存在或已下架");
        }
        
        // 生成订单号
        String orderNo = "M" + System.currentTimeMillis() + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();
        
        // 创建订单
        MemberOrder order = new MemberOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setPackageId(memberPackage.getId());
        order.setPackageName(memberPackage.getName());
        order.setAmount(memberPackage.getCurrentPrice());
        order.setStatus(0);  // 待支付
        order.setPayType(request.getPayType());
        order.setValidDays(memberPackage.getValidDays());
        
        orderMapper.insert(order);
        
        log.info("用户 {} 创建会员订单成功, orderNo: {}", userId, orderNo);
        
        // 返回订单信息和预支付参数（这里预留，实际需要对接支付）
        Map<String, Object> result = new HashMap<>();
        result.put("orderId", order.getId());
        result.put("orderNo", orderNo);
        result.put("amount", memberPackage.getCurrentPrice());
        result.put("packageName", memberPackage.getName());
        
        // TODO: 对接微信支付/支付宝，获取预支付参数
        // 这里返回模拟数据
        Map<String, String> payParams = new HashMap<>();
        payParams.put("appId", "your_app_id");
        payParams.put("timeStamp", String.valueOf(System.currentTimeMillis() / 1000));
        payParams.put("nonceStr", IdUtil.fastSimpleUUID());
        payParams.put("package", "prepay_id=mock_prepay_id");
        payParams.put("signType", "RSA");
        payParams.put("paySign", "mock_pay_sign");
        
        result.put("payParams", payParams);
        
        return result;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(String orderNo, String transactionId) {
        // 查询订单
        LambdaQueryWrapper<MemberOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MemberOrder::getOrderNo, orderNo);
        MemberOrder order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            throw new BusinessException(ResultCode.ORDER_NOT_FOUND);
        }
        
        if (order.getStatus() != 0) {
            log.warn("订单已处理, orderNo: {}, status: {}", orderNo, order.getStatus());
            return;
        }
        
        // 更新订单状态
        order.setStatus(1);  // 已支付
        order.setTransactionId(transactionId);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        // 更新用户会员状态
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            user.setIsMember(1);
            
            // 查询套餐获取会员等级
            MemberPackage memberPackage = packageMapper.selectById(order.getPackageId());
            if (memberPackage != null) {
                user.setMemberLevel(memberPackage.getMemberLevel());
            }
            
            // 计算会员到期时间
            LocalDateTime expireTime;
            if (user.getMemberExpireTime() != null && user.getMemberExpireTime().isAfter(LocalDateTime.now())) {
                // 如果现有会员未过期，则在原有基础上叠加
                expireTime = user.getMemberExpireTime().plusDays(order.getValidDays());
            } else {
                // 新开通或已过期，从现在开始计算
                expireTime = LocalDateTime.now().plusDays(order.getValidDays());
            }
            user.setMemberExpireTime(expireTime);
            
            userMapper.updateById(user);
            
            log.info("用户 {} 会员开通成功, 到期时间: {}", user.getId(), expireTime);
        }
    }
    
    /**
     * 转换为套餐响应DTO
     */
    private MemberPackageResponse toPackageResponse(MemberPackage memberPackage) {
        MemberPackageResponse response = new MemberPackageResponse();
        BeanUtil.copyProperties(memberPackage, response);
        
        // 解析权益列表
        if (StrUtil.isNotBlank(memberPackage.getBenefits())) {
            response.setBenefits(JSONUtil.toList(memberPackage.getBenefits(), String.class));
        } else {
            response.setBenefits(Collections.emptyList());
        }
        
        // 推荐标签判断
        response.setIsRecommend("推荐".equals(memberPackage.getTag()));
        
        return response;
    }
}
