package com.jiguang.info.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jiguang.info.entity.FileHash;
import com.jiguang.info.mapper.FileHashMapper;
import com.jiguang.info.service.FileHashService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 文件哈希服务实现类
 * 
 * @author DewuInfo Team
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileHashServiceImpl implements FileHashService {
    
    private final FileHashMapper fileHashMapper;
    
    @Override
    public FileHash getByHash(String hash) {
        if (hash == null || hash.isEmpty()) {
            return null;
        }
        
        LambdaQueryWrapper<FileHash> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileHash::getHash, hash)
                .eq(FileHash::getDeleted, 0);
        
        return fileHashMapper.selectOne(wrapper);
    }
    
    @Override
    public boolean exists(String hash) {
        FileHash fileHash = getByHash(hash);
        return fileHash != null;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileHash recordFileHash(String hash, String fileUrl, Long fileSize, 
                                     String originalName, String extension) {
        // 先检查是否已存在
        FileHash existing = getByHash(hash);
        if (existing != null) {
            // 已存在则复用，更新上传次数
            return reuseFile(hash);
        }
        
        // 创建新记录
        FileHash fileHash = new FileHash();
        fileHash.setHash(hash);
        fileHash.setFileUrl(fileUrl);
        fileHash.setFileSize(fileSize);
        fileHash.setOriginalName(originalName);
        fileHash.setExtension(extension);
        fileHash.setUploadCount(1);
        
        fileHashMapper.insert(fileHash);
        
        log.info("文件哈希记录成功: hash={}, url={}", hash, fileUrl);
        
        return fileHash;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public FileHash reuseFile(String hash) {
        LambdaUpdateWrapper<FileHash> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(FileHash::getHash, hash)
                .eq(FileHash::getDeleted, 0)
                .setSql("upload_count = upload_count + 1");
        
        int updated = fileHashMapper.update(null, wrapper);
        
        if (updated > 0) {
            log.info("文件复用成功: hash={}", hash);
        }
        
        return getByHash(hash);
    }
}
