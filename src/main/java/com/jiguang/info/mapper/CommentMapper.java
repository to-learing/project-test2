package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 评论 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
    
    /**
     * 增加点赞数
     */
    @Update("UPDATE t_comment SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(@Param("id") Long id);
    
    /**
     * 减少点赞数
     */
    @Update("UPDATE t_comment SET like_count = GREATEST(like_count - 1, 0) WHERE id = #{id}")
    int decrementLikeCount(@Param("id") Long id);

    /**
     * 按业务类型和业务ID逻辑删除评论
     */
    @Update("UPDATE t_comment SET deleted = 1 WHERE biz_type = #{bizType} AND biz_id = #{bizId} AND deleted = 0")
    int softDeleteByBiz(@Param("bizType") Integer bizType, @Param("bizId") Long bizId);

    /**
     * 按业务类型和业务ID逻辑删除关联评论的点赞记录
     */
    @Update("UPDATE t_comment_like SET deleted = 1 WHERE comment_id IN (SELECT id FROM t_comment WHERE biz_type = #{bizType} AND biz_id = #{bizId}) AND deleted = 0")
    int softDeleteCommentLikesByBiz(@Param("bizType") Integer bizType, @Param("bizId") Long bizId);
}
