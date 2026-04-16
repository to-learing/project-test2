package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.CommentLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 评论点赞 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface CommentLikeMapper extends BaseMapper<CommentLike> {
    
    /**
     * 查询评论点赞记录（包括已删除的）
     * 用于支持点赞恢复功能
     * 
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return 点赞记录（可能为null或deleted=1的记录）
     */
    @Select("SELECT * FROM t_comment_like WHERE user_id = #{userId} AND comment_id = #{commentId}")
    CommentLike selectByUserAndComment(@Param("userId") Long userId, @Param("commentId") Long commentId);
    
    /**
     * 查询有效的点赞记录（未删除）
     * 
     * @param userId    用户ID
     * @param commentId 评论ID
     * @return 有效点赞记录
     */
    @Select("SELECT * FROM t_comment_like WHERE user_id = #{userId} AND comment_id = #{commentId} AND deleted = 0")
    CommentLike selectValidByUserAndComment(@Param("userId") Long userId, @Param("commentId") Long commentId);
    
    /**
     * 恢复点赞（将deleted设为0）
     * 
     * @param id 记录ID
     * @return 影响行数
     */
    @Update("UPDATE t_comment_like SET deleted = 0, update_time = NOW() WHERE id = #{id}")
    int restoreLike(@Param("id") Long id);
    
    /**
     * 取消点赞（将deleted设为1）
     * 
     * @param id 记录ID
     * @return 影响行数
     */
    @Update("UPDATE t_comment_like SET deleted = 1, update_time = NOW() WHERE id = #{id} AND deleted = 0")
    int cancelLike(@Param("id") Long id);
    
    /**
     * 批量查询用户对多个评论的点赞状态
     * 
     * @param userId     用户ID
     * @param commentIds 评论ID列表
     * @return 已点赞的评论ID列表
     */
    @Select("<script>" +
            "SELECT comment_id FROM t_comment_like " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "AND comment_id IN " +
            "<foreach item='id' collection='commentIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Long> selectLikedCommentIds(@Param("userId") Long userId, @Param("commentIds") List<Long> commentIds);
}
