package com.jiguang.info.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 文件哈希映射表
 * 用于实现文件去重上传
 * 
 * @author DewuInfo Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_file_hash")
public class FileHash extends BaseEntity {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 文件哈希值（MD5）
     */
    private String hash;
    
    /**
     * 文件访问URL
     */
    private String fileUrl;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 原始文件名
     */
    private String originalName;
    
    /**
     * 文件扩展名
     */
    private String extension;
    
    /**
     * 上传次数（统计复用次数）
     */
    private Integer uploadCount;
}
