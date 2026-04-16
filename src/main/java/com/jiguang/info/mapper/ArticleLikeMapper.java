package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.ArticleLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 文章点赞 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface ArticleLikeMapper extends BaseMapper<ArticleLike> {
    
    /**
     * 查询文章点赞记录（包括已删除的）
     * 用于支持点赞恢复功能
     * 
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 点赞记录（可能为null或deleted=1的记录）
     */
    @Select("SELECT * FROM t_article_like WHERE user_id = #{userId} AND article_id = #{articleId}")
    ArticleLike selectByUserAndArticle(@Param("userId") Long userId, @Param("articleId") Long articleId);
    
    /**
     * 查询有效的点赞记录（未删除）
     * 
     * @param userId    用户ID
     * @param articleId 文章ID
     * @return 有效点赞记录
     */
    @Select("SELECT * FROM t_article_like WHERE user_id = #{userId} AND article_id = #{articleId} AND deleted = 0")
    ArticleLike selectValidByUserAndArticle(@Param("userId") Long userId, @Param("articleId") Long articleId);
    
    /**
     * 恢复点赞（将deleted设为0）
     * 
     * @param id 记录ID
     * @return 影响行数
     */
    @Update("UPDATE t_article_like SET deleted = 0, update_time = NOW() WHERE id = #{id}")
    int restoreLike(@Param("id") Long id);
    
    /**
     * 取消点赞（将deleted设为1）
     * 
     * @param id 记录ID
     * @return 影响行数
     */
    @Update("UPDATE t_article_like SET deleted = 1, update_time = NOW() WHERE id = #{id} AND deleted = 0")
    int cancelLike(@Param("id") Long id);
    
    /**
     * 批量查询用户对多篇文章的点赞状态
     * 
     * @param userId     用户ID
     * @param articleIds 文章ID列表
     * @return 已点赞的文章ID列表
     */
    @Select("<script>" +
            "SELECT article_id FROM t_article_like " +
            "WHERE user_id = #{userId} AND deleted = 0 " +
            "AND article_id IN " +
            "<foreach item='id' collection='articleIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            "</script>")
    List<Long> selectLikedArticleIds(@Param("userId") Long userId, @Param("articleIds") List<Long> articleIds);
}
