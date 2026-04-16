package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文章实体类
 * 用于行业案例、行业趋势、爆款打法等内容
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_article")
public class Article extends BaseEntity {
    
    /**
     * 文章标题
     */
    private String title;
    
    /**
     * 文章摘要
     */
    private String summary;
    
    /**
     * 封面图URL
     */
    private String coverImage;
    
    /**
     * 文章内容（富文本HTML）
     */
    private String content;
    
    /**
     * 纯文本内容（用于截断展示）
     */
    private String plainContent;
    
    /**
     * 文章类型 1-行业案例 2-行业趋势 3-爆款打法
     */
    private Integer articleType;
    
    /**
     * 作者ID
     */
    private Long authorId;

    
    /**
     * 分类ID
     */
    private Long categoryId;
    
    /**
     * 阅读量
     */
    private Long viewCount;
    
    /**
     * 点赞数
     */
    private Long likeCount;
    
    /**
     * 评论数
     */
    private Long commentCount;
    
    /**
     * 收藏数
     */
    private Long favoriteCount;
    
    /**
     * 是否推荐 0-否 1-是
     */
    private Integer isRecommend;
    
    /**
     * 是否置顶 0-否 1-是
     */
    private Integer isTop;
    
    /**
     * 是否仅会员可见 0-否 1-是
     */
    private Integer isMemberOnly;
    
    /**
     * 状态 0-草稿 1-已发布 2-已下架
     */
    private Integer status;
    
    /**
     * 排序权重
     */
    private Integer sortOrder;
    
    /**
     * 关键词（用于搜索，逗号分隔）
     */
    private String keywords;
    
    /**
     * 当前用户是否已点赞（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isLiked;
    
    /**
     * 当前用户是否已收藏（非数据库字段）
     */
    @TableField(exist = false)
    private Boolean isFavorited;
}
