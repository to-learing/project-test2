package com.jiguang.info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jiguang.info.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员Mapper（只读，用于获取文章作者信息）
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {
}
