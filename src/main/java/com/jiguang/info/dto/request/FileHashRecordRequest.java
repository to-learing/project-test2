package com.jiguang.info.dto.request;

import lombok.Data;

/**
 * 文件哈希记录请求 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class FileHashRecordRequest {
    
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
}
