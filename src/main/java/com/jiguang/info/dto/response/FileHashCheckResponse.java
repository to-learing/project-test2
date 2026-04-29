package com.jiguang.info.dto.response;

import lombok.Data;

/**
 * 文件哈希检查响应 DTO
 * 
 * @author DewuInfo Team
 */
@Data
public class FileHashCheckResponse {
    
    /**
     * 文件是否已存在
     */
    private Boolean exists;
    
    /**
     * 文件访问URL（存在时返回）
     */
    private String fileUrl;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 上传次数（统计复用次数）
     */
    private Integer uploadCount;
    
    public static FileHashCheckResponse ofExists(String fileUrl, Long fileSize, Integer uploadCount) {
        FileHashCheckResponse response = new FileHashCheckResponse();
        response.setExists(true);
        response.setFileUrl(fileUrl);
        response.setFileSize(fileSize);
        response.setUploadCount(uploadCount);
        return response;
    }
    
    public static FileHashCheckResponse ofNotExists() {
        FileHashCheckResponse response = new FileHashCheckResponse();
        response.setExists(false);
        return response;
    }
}
