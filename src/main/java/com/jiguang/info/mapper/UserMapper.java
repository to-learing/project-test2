package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据 OpenID 查询用户
     * 
     * @param openId 微信OpenID
     * @return 用户信息
     */
    User selectByOpenId(@Param("openId") String openId);
    
    /**
     * 统计用户话题数
     * 
     * @param userId 用户ID
     * @return 话题数
     */
    @Select("SELECT COUNT(*) FROM t_topic WHERE user_id = #{userId} AND deleted = 0 AND status = 1")
    int countTopics(@Param("userId") Long userId);
    
    /**
     * 统计用户获赞数（用户发布的所有话题的点赞总数）
     * 
     * @param userId 用户ID
     * @return 获赞数
     */
    @Select("SELECT COALESCE(SUM(like_count), 0) FROM t_topic WHERE user_id = #{userId} AND deleted = 0 AND status = 1")
    int countLikes(@Param("userId") Long userId);
}
