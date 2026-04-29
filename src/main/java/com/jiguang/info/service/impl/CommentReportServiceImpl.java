package com.jiguang.info.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jiguang.info.common.ResultCode;
import com.jiguang.info.entity.Comment;
import com.jiguang.info.entity.CommentReport;
import com.jiguang.info.exception.BusinessException;
import com.jiguang.info.mapper.CommentMapper;
import com.jiguang.info.mapper.CommentReportMapper;
import com.jiguang.info.service.CommentReportService;
import com.jiguang.info.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 评论举报服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CommentReportServiceImpl extends ServiceImpl<CommentReportMapper, CommentReport> implements CommentReportService {
    
    private final CommentMapper commentMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reportComment(Long commentId, Integer reasonType, String reason) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        
        // 检查评论是否存在
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || comment.getStatus() != 1) {
            throw new BusinessException(ResultCode.COMMENT_NOT_FOUND);
        }
        
        // 不能举报自己的评论
        if (userId.equals(comment.getUserId())) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "不能举报自己的评论");
        }
        
        // 检查是否已举报过
        if (hasReported(userId, commentId)) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "您已举报过该评论");
        }
        
        // 创建举报记录
        CommentReport report = new CommentReport();
        report.setUserId(userId);
        report.setCommentId(commentId);
        report.setReasonType(reasonType);
        report.setReason(reason);
        report.setStatus(0); // 待处理
        
        save(report);
        
        log.info("用户 {} 举报评论成功, commentId: {}, reasonType: {}", userId, commentId, reasonType);
    }
    
    @Override
    public boolean hasReported(Long userId, Long commentId) {
        if (userId == null || commentId == null) {
            return false;
        }
        
        LambdaQueryWrapper<CommentReport> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentReport::getUserId, userId)
                .eq(CommentReport::getCommentId, commentId);
        
        return count(wrapper) > 0;
    }
}
