package com.jiguang.info.service;

import com.jiguang.info.entity.FileHash;

/**
 * 文件哈希服务接口
 * 
 * @author DewuInfo Team
 */
public interface FileHashService {
    
    /**
     * 根据哈希值查询文件信息
     * 
     * @param hash 文件哈希值（MD5）
     * @return 文件哈希对象，不存在返回 null
     */
    FileHash getByHash(String hash);
    
    /**
     * 检查文件是否已存在
     * 
     * @param hash 文件哈希值
     * @return 存在返回 true
     */
    boolean exists(String hash);
    
    /**
     * 记录文件哈希映射
     * 
     * @param hash        文件哈希值
     * @param fileUrl     文件访问URL
     * @param fileSize    文件大小
     * @param originalName 原始文件名
     * @param extension   文件扩展名
     * @return 文件哈希对象
     */
    FileHash recordFileHash(String hash, String fileUrl, Long fileSize, 
                             String originalName, String extension);
    
    /**
     * 复用已存在的文件（上传次数+1）
     * 
     * @param hash 文件哈希值
     * @return 文件哈希对象
     */
    FileHash reuseFile(String hash);
}
