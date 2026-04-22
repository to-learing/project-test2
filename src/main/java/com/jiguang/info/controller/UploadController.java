package com.jiguang.info.controller;

import cn.hutool.core.util.StrUtil;
import com.jiguang.info.common.Result;
import com.jiguang.info.dto.request.FileHashRecordRequest;
import com.jiguang.info.dto.response.FileHashCheckResponse;
import com.jiguang.info.entity.FileHash;
import com.jiguang.info.service.FileHashService;
import com.jiguang.info.util.FileUploadUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 文件上传控制器
 * 
 * @author DewuInfo Team
 */
@Tag(name = "文件上传接口", description = "图片上传、文件去重检查等")
@Slf4j
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {
    
    private final FileUploadUtil fileUploadUtil;
    private final FileHashService fileHashService;
    
    /**
     * 上传单个文件
     */
    @Operation(summary = "上传单个文件", description = "上传单个图片文件，返回访问URL")
    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) throws IOException {
        String url = fileUploadUtil.upload(file);
        return Result.success(url);
    }
    
    /**
     * 批量上传文件
     */
    @Operation(summary = "批量上传文件", description = "批量上传图片文件，返回访问URL列表")
    @PostMapping("/images")
    public Result<List<String>> uploadImages(@RequestParam("files") MultipartFile[] files) throws IOException {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            String url = fileUploadUtil.upload(file);
            urls.add(url);
        }
        return Result.success(urls);
    }
    
    /**
     * 检查文件是否已存在（根据文件哈希值）
     */
    @Operation(summary = "检查文件是否已存在", description = "根据文件MD5哈希值检查文件是否已上传过，存在则返回访问URL")
    @Parameter(name = "hash", description = "文件MD5哈希值", required = true)
    @GetMapping("/check")
    public Result<FileHashCheckResponse> checkFile(@RequestParam("hash") String hash) {
        if (StrUtil.isBlank(hash)) {
            return Result.error("哈希值不能为空");
        }
        
        FileHash fileHash = fileHashService.getByHash(hash);
        
        if (fileHash != null) {
            log.info("文件已存在: hash={}, url={}", hash, fileHash.getFileUrl());
            FileHashCheckResponse response = FileHashCheckResponse.ofExists(
                fileHash.getFileUrl(),
                fileHash.getFileSize(),
                fileHash.getUploadCount()
            );
            return Result.success(response);
        } else {
            log.info("文件不存在: hash={}", hash);
            return Result.success(FileHashCheckResponse.ofNotExists());
        }
    }
    
    /**
     * 记录文件哈希映射
     */
    @Operation(summary = "记录文件哈希映射", description = "上传文件成功后，记录文件哈希与URL的映射关系")
    @PostMapping("/record")
    public Result<Boolean> recordFileHash(@RequestBody FileHashRecordRequest request) {
        if (StrUtil.isBlank(request.getHash())) {
            return Result.error("哈希值不能为空");
        }
        if (StrUtil.isBlank(request.getFileUrl())) {
            return Result.error("文件URL不能为空");
        }
        
        FileHash fileHash = fileHashService.recordFileHash(
            request.getHash(),
            request.getFileUrl(),
            request.getFileSize(),
            request.getOriginalName(),
            request.getExtension()
        );
        
        log.info("文件哈希记录完成: hash={}, url={}", request.getHash(), request.getFileUrl());
        
        return Result.success(true);
    }
}
