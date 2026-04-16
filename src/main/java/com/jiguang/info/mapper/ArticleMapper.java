package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.Article;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 文章 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
    
    /**
     * 增加阅读量
     * 
     * @param id 文章ID
     * @return 影响行数
     */
    @Update("UPDATE t_article SET view_count = view_count + 1 WHERE id = #{id}")
    int incrementViewCount(@Param("id") Long id);
    
    /**
     * 增加点赞数
     * 
     * @param id 文章ID
     * @return 影响行数
     */
    @Update("UPDATE t_article SET like_count = like_count + 1 WHERE id = #{id}")
    int incrementLikeCount(@Param("id") Long id);
    
    /**
     * 减少点赞数
     * 
     * @param id 文章ID
     * @return 影响行数
     */
    @Update("UPDATE t_article SET like_count = GREATEST(like_count - 1, 0) WHERE id = #{id}")
    int decrementLikeCount(@Param("id") Long id);
    
    /**
     * 增加评论数
     * 
     * @param id 文章ID
     * @return 影响行数
     */
    @Update("UPDATE t_article SET comment_count = comment_count + 1 WHERE id = #{id}")
    int incrementCommentCount(@Param("id") Long id);
}
