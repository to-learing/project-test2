package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.TopicTag;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 话题标签 Mapper 接口
 * 
 * @author DewuInfo Team
 */
@Mapper
public interface TopicTagMapper extends BaseMapper<TopicTag> {
    
    /**
     * 根据标签名称查询
     * @param name 标签名称
     * @return 话题标签
     */
    default TopicTag selectByName(String name) {
        return selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TopicTag>()
                .eq(TopicTag::getName, name)
                .eq(TopicTag::getStatus, 1));
    }
    
    /**
     * 增加使用次数
     * @param id 标签ID
     * @return 影响行数
     */
    @Update("UPDATE t_topic_tag SET use_count = use_count + 1 WHERE id = #{id}")
    int incrementUseCount(@Param("id") Long id);
    
    /**
     * 批量增加使用次数
     * @param names 标签名称列表
     * @return 影响行数
     */
    @Update("<script>" +
            "UPDATE t_topic_tag SET use_count = use_count + 1 " +
            "WHERE name IN " +
            "<foreach collection='names' item='name' open='(' separator=',' close=')'>" +
            "#{name}" +
            "</foreach>" +
            "</script>")
    int batchIncrementUseCount(@Param("names") java.util.List<String> names);
}
