package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.entity.CommentReport;

/**
 * 评论举报服务接口
 * 
 * @author DewuInfo Team
 */
public interface CommentReportService extends IService<CommentReport> {
    
    /**
     * 举报评论
     * 
     * @param commentId 评论ID
     * @param reasonType 举报原因类型
     * @param reason 举报原因
     */
    void reportComment(Long commentId, Integer reasonType, String reason);
    
    /**
     * 检查用户是否已举报该评论
     * 
     * @param userId 用户ID
     * @param commentId 评论ID
     * @return 是否已举报
     */
    boolean hasReported(Long userId, Long commentId);
}
