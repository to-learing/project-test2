package com.jiguang.info.util;

import cn.hutool.core.util.StrUtil;
import com.jiguang.info.config.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 文件上传工具类
 * 
 * @author DewuInfo Team
 */
@Component
@RequiredArgsConstructor
public class FileUploadUtil {
    
    private final AppProperties appProperties;
    
    /**
     * 上传文件
     * 
     * @param file 文件
     * @return 访问URL
     * @throws IOException IO异常
     */
    public String upload(MultipartFile file) throws IOException {
        // 验证文件
        validateFile(file);
        
        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = getFileExtension(originalFilename);
        String newFilename = generateFilename(extension);
        
        // 生成按日期分目录的路径
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = datePath + "/" + newFilename;
        
        // 创建目录
        Path uploadPath = Paths.get(appProperties.getUpload().getPath(), datePath);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        // 保存文件
        Path filePath = uploadPath.resolve(newFilename);
        file.transferTo(filePath.toFile());
        
        // 返回访问URL
        return appProperties.getUpload().getDomain() + "/uploads/" + relativePath;
    }
    
    /**
     * 验证文件
     * 
     * @param file 文件
     */
    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        // 检查文件大小
        long maxSize = appProperties.getUpload().getMaxSize() * 1024 * 1024L;
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("文件大小超出限制，最大 " + appProperties.getUpload().getMaxSize() + "MB");
        }
        
        // 检查文件类型
        String extension = getFileExtension(file.getOriginalFilename());
        Set<String> allowedTypes = Arrays.stream(appProperties.getUpload().getAllowedTypes().split(","))
                .map(String::toLowerCase)
                .map(String::trim)
                .collect(Collectors.toSet());
        
        if (!allowedTypes.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("不支持的文件类型: " + extension);
        }
    }
    
    /**
     * 获取文件扩展名
     * 
     * @param filename 文件名
     * @return 扩展名
     */
    private String getFileExtension(String filename) {
        if (StrUtil.isBlank(filename)) {
            return "";
        }
        int dotIndex = filename.lastIndexOf('.');
        return dotIndex > 0 ? filename.substring(dotIndex + 1) : "";
    }
    
    /**
     * 生成唯一文件名
     * 
     * @param extension 扩展名
     * @return 新文件名
     */
    private String generateFilename(String extension) {
        return UUID.randomUUID().toString().replace("-", "") + "." + extension;
    }
}
