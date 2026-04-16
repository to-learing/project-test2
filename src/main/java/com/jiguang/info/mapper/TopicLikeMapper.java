package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.TopicLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 话题点赞 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface TopicLikeMapper extends BaseMapper<TopicLike> {
    
    /**
     * 查询话题点赞记录（包括已删除的）
     * 用于支持点赞恢复功能
     * 
     * @param userId  用户ID
     * @param topicId 话题ID
     * @return 点赞记录（可能为null或deleted=1的记录）
     */
    @Select("SELECT * FROM t_topic_like WHERE user_id = #{userId} AND topic_id = #{topicId}")
    TopicLike selectByUserAndTopic(@Param("userId") Long userId, @Param("topicId") Long topicId);

    /**
     * 按话题ID逻辑删除点赞记录
     */
    @Update("UPDATE t_topic_like SET deleted = 1 WHERE topic_id = #{topicId} AND deleted = 0")
    int softDeleteByTopicId(@Param("topicId") Long topicId);
    
    /**
     * 查询有效的点赞记录（未删除）
     * 
     * @param userId  用户ID
     * @param topicId 话题ID
     * @return 有效点赞记录
     */
    @Select("SELECT * FROM t_topic_like WHERE user_id = #{userId} AND topic_id = #{topicId} AND deleted = 0")
    TopicLike selectValidByUserAndTopic(@Param("userId") Long userId, @Param("topicId") Long topicId);
    
    /**
     * 恢复点赞（将deleted设为0）
     * 
     * @param id 记录ID
     * @return 影响行数
     */
    @Update("UPDATE t_topic_like SET deleted = 0, update_time = NOW() WHERE id = #{id}")
    int restoreLike(@Param("id") Long id);
    
    /**
     * 取消点赞（将deleted设为1）
     * 
     * @param id 记录ID
     * @return 影响行数
     */
    @Update("UPDATE t_topic_like SET deleted = 1, update_time = NOW() WHERE id = #{id} AND deleted = 0")
    int cancelLike(@Param("id") Long id);
    
    /**
     * 批量查询用户对多个话题的点赞状态
     * 
     * @param userId   用户ID
     * @param topicIds 话题ID列表
     * @return 已点赞的话题ID列表
     */
    @Select("<script>" +
            "SELECT topic_id FROM t_topic_like " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "AND topic_id IN " +
            "<foreach item='id' collection='topicIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Long> selectLikedTopicIds(@Param("userId") Long userId, @Param("topicIds") List<Long> topicIds);
}
