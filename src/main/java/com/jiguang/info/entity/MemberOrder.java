package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 会员订单实体类
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_member_order")
public class MemberOrder extends BaseEntity {
    
    /**
     * 订单号（唯一）
     */
    private String orderNo;
    
    /**
     * 用户ID
     */
    private Long userId;
    
    /**
     * 套餐ID
     */
    private Long packageId;
    
    /**
     * 套餐名称（冗余）
     */
    private String packageName;
    
    /**
     * 订单金额（元）
     */
    private BigDecimal amount;
    
    /**
     * 订单状态 0-待支付 1-已支付 2-已取消 3-已退款
     */
    private Integer status;
    
    /**
     * 支付方式 1-微信 2-支付宝
     */
    private Integer payType;
    
    /**
     * 第三方支付流水号
     */
    private String transactionId;
    
    /**
     * 支付时间
     */
    private LocalDateTime payTime;
    
    /**
     * 会员有效天数
     */
    private Integer validDays;
    
    /**
     * 备注
     */
    private String remark;
}
