package com.jiguang.info.controller;

import com.jiguang.info.common.Result;
import com.jiguang.info.util.FileUploadUtil;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "文件上传接口", description = "图片上传等")
@Slf4j
@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class UploadController {
    
    private final FileUploadUtil fileUploadUtil;
    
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
}
