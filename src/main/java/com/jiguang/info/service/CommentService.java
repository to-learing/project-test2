package com.jiguang.info.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jiguang.info.common.PageResult;
import com.jiguang.info.dto.request.CommentCreateRequest;
import com.jiguang.info.dto.response.CommentResponse;
import com.jiguang.info.entity.Comment;

/**
 * 评论服务接口
 * 
 * @author DewuInfo Team
 */
public interface CommentService extends IService<Comment> {
    
    /**
     * 获取评论列表（兼容旧接口）
     * 
     * @param bizType 业务类型 1-文章 2-话题
     * @param bizId   业务ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<CommentResponse> getCommentList(Integer bizType, Long bizId, Integer pageNum, Integer pageSize);
    
    /**
     * 获取评论列表（包含嵌套子评论）
     * 
     * @param bizType 业务类型 1-文章 2-话题
     * @param bizId   业务ID
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @param childrenLimit 每个评论显示的子评论数量
     * @return 分页结果
     */
    PageResult<CommentResponse> getCommentListWithChildren(Integer bizType, Long bizId, Integer pageNum, Integer pageSize, Integer childrenLimit);
    
    /**
     * 获取子评论列表（分页）
     * 
     * @param parentId 父评论ID（一级评论ID）
     * @param pageNum 页码
     * @param pageSize 每页数量
     * @return 分页结果
     */
    PageResult<CommentResponse> getChildComments(Long parentId, Integer pageNum, Integer pageSize);
    
    /**
     * 发表评论
     * 
     * @param request 评论内容
     * @return 评论ID
     */
    Long createComment(CommentCreateRequest request);
    
    /**
     * 删除评论（仅作者可删除）
     * 
     * @param id 评论ID
     */
    void deleteComment(Long id);
    
    /**
     * 置顶/取消置顶评论（仅业务作者可操作）
     * 
     * @param id 评论ID
     * @param isTop 是否置顶
     */
    void toggleTop(Long id, Boolean isTop);
}
