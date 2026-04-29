package com.jiguang.info.controller;

import com.jiguang.info.common.PageResult;
import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.CommentCreateRequest;
import com.jiguang.info.dto.request.CommentReportRequest;
import com.jiguang.info.dto.response.CommentResponse;
import com.jiguang.info.service.CommentReportService;
import com.jiguang.info.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 评论控制器
 * 处理文章和话题的评论接口
 * 
 * @author DewuInfo Team
 */
@Tag(name = "评论接口", description = "评论功能")
@RestController
@RequestMapping("/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentService commentService;
    private final CommentReportService commentReportService;
    
    /**
     * 获取评论列表（包含嵌套子评论）
     */
    @Operation(summary = "获取评论列表", description = "获取文章或话题的评论列表，一级评论带有前N条子评论")
    @GetMapping("/list")
    public Result<PageResult<CommentResponse>> getCommentList(
            @Parameter(description = "业务类型 1-文章 2-话题") @RequestParam Integer bizType,
            @Parameter(description = "业务ID") @RequestParam Long bizId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "每个评论显示的子评论数量") @RequestParam(defaultValue = "3") Integer childrenLimit) {
        PageResult<CommentResponse> result = commentService.getCommentListWithChildren(bizType, bizId, pageNum, pageSize, childrenLimit);
        return Result.success(result);
    }
    
    /**
     * 获取子评论列表（分页）
     */
    @Operation(summary = "获取子评论列表", description = "分页获取某个一级评论的子评论列表")
    @GetMapping("/children")
    public Result<PageResult<CommentResponse>> getChildComments(
            @Parameter(description = "父评论ID（一级评论ID）") @RequestParam Long parentId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "10") Integer pageSize) {
        PageResult<CommentResponse> result = commentService.getChildComments(parentId, pageNum, pageSize);
        return Result.success(result);
    }
    
    /**
     * 发表评论
     */
    @Operation(summary = "发表评论", description = "对文章或话题发表评论/回复")
    @PostMapping
    public Result<Long> createComment(@Valid @RequestBody CommentCreateRequest request) {
        Long commentId = commentService.createComment(request);
        return Result.success("评论成功", commentId);
    }
    
    /**
     * 删除评论
     */
    @Operation(summary = "删除评论", description = "删除自己发表的评论，或作者删除他人评论")
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.deleteComment(id);
        return Result.success();
    }
    
    /**
     * 置顶评论
     */
    @Operation(summary = "置顶评论", description = "作者置顶评论（仅一级评论）")
    @PostMapping("/{id}/top")
    public Result<Void> topComment(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.toggleTop(id, true);
        return Result.success();
    }
    
    /**
     * 取消置顶评论
     */
    @Operation(summary = "取消置顶评论", description = "作者取消置顶评论")
    @DeleteMapping("/{id}/top")
    public Result<Void> unTopComment(
            @Parameter(description = "评论ID") @PathVariable Long id) {
        commentService.toggleTop(id, false);
        return Result.success();
    }
    
    /**
     * 举报评论
     */
    @Operation(summary = "举报评论", description = "举报违规评论")
    @PostMapping("/report")
    public Result<Void> reportComment(@Valid @RequestBody CommentReportRequest request) {
        commentReportService.reportComment(request.getCommentId(), request.getReasonType(), request.getReason());
        return Result.success("举报成功，感谢您的反馈", null);
    }
}
