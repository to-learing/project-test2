package com.jiguang.info.common;

import lombok.Getter;

/**
 * 响应状态码枚举
 * 
 * @author DewuInfo Team
 */
@Getter
public enum ResultCode {
    
    // 成功
    SUCCESS(200, "操作成功"),
    
    // 客户端错误 4xx
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),
    
    // 服务端错误 5xx
    ERROR(500, "服务器内部错误"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用"),
    
    // 业务错误 1xxx
    PARAM_ERROR(1001, "参数校验失败"),
    USER_NOT_FOUND(1002, "用户不存在"),
    USER_DISABLED(1003, "用户已被禁用"),
    
    // 认证错误 2xxx
    TOKEN_EXPIRED(2001, "登录已过期，请重新登录"),
    TOKEN_INVALID(2002, "无效的登录凭证"),
    LOGIN_FAILED(2003, "登录失败"),
    WECHAT_LOGIN_FAILED(2004, "微信登录失败"),
    
    // 会员相关 3xxx
    MEMBER_REQUIRED(3001, "该内容仅会员可查看"),
    MEMBER_EXPIRED(3002, "会员已过期"),
    ORDER_NOT_FOUND(3003, "订单不存在"),
    ORDER_PAID(3004, "订单已支付"),
    
    // 内容相关 4xxx
    ARTICLE_NOT_FOUND(4001, "文章不存在"),
    TOPIC_NOT_FOUND(4002, "话题不存在"),
    COMMENT_NOT_FOUND(4003, "评论不存在"),
    ALREADY_LIKED(4004, "已经点赞过了"),
    NOT_LIKED(4005, "还未点赞"),
    
    // 文件上传 5xxx
    FILE_TYPE_NOT_ALLOWED(5001, "不支持的文件类型"),
    FILE_SIZE_EXCEEDED(5002, "文件大小超出限制"),
    FILE_UPLOAD_FAILED(5003, "文件上传失败");
    
    /**
     * 状态码
     */
    private final Integer code;
    
    /**
     * 状态消息
     */
    private final String message;
    
    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
}
