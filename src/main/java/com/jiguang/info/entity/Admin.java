package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 管理员实体类（只读，用于获取文章作者信息）
 * 对应 admin 后台的 sys_admin 表
 */
@Data
@TableName("sys_admin")
public class Admin {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 头像URL */
    private String avatar;
}
