package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.UserFollow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户关注关系 Mapper
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface UserFollowMapper extends BaseMapper<UserFollow> {

    /**
     * 查询关注关系（包含已逻辑删除的数据）
     */
    @Select("SELECT id, user_id, followed_user_id, create_time, update_time, deleted " +
        "FROM t_user_follow WHERE user_id = #{userId} AND followed_user_id = #{followedUserId} LIMIT 1")
    UserFollow selectAnyStatus(@Param("userId") Long userId, @Param("followedUserId") Long followedUserId);

    /**
     * 恢复已删除的关注关系
     */
    @Update("UPDATE t_user_follow SET deleted = 0, update_time = NOW() " +
        "WHERE user_id = #{userId} AND followed_user_id = #{followedUserId} AND deleted = 1")
    int restoreFollow(@Param("userId") Long userId, @Param("followedUserId") Long followedUserId);
    
    /**
     * 统计用户关注数
     */
    @Select("SELECT COUNT(*) FROM t_user_follow WHERE user_id = #{userId} AND deleted = 0")
    int countFollowing(@Param("userId") Long userId);
    
    /**
     * 统计用户粉丝数
     */
    @Select("SELECT COUNT(*) FROM t_user_follow WHERE followed_user_id = #{userId} AND deleted = 0")
    int countFollowers(@Param("userId") Long userId);
    
    /**
     * 检查是否已关注
     */
    @Select("SELECT COUNT(*) > 0 FROM t_user_follow WHERE user_id = #{userId} AND followed_user_id = #{followedUserId} AND deleted = 0")
    boolean isFollowing(@Param("userId") Long userId, @Param("followedUserId") Long followedUserId);
    
    /**
     * 批量检查是否已关注
     */
    @Select("<script>" +
            "SELECT followed_user_id FROM t_user_follow " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "AND followed_user_id IN " +
            "<foreach collection='userIds' item='id' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Long> batchCheckFollowing(@Param("userId") Long userId, @Param("userIds") List<Long> userIds);
}
