package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.exception.BusinessException;
import com.cherrysigma.practise.service.FileStorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileUploadController {
    @Autowired
    private FileStorageService fileStorageService;

    @PostMapping("/upload/image")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        final long MAX_FSIZE = 1024 * 1024; // 1MB
        // check file size
        if (file.getSize() > MAX_FSIZE) {
            throw new BusinessException("文件大小超过限制，最大允许1MB");
        }
        // check file type
        String contentType = file.getContentType();
        if (contentType == null || (!contentType.startsWith("image/"))) {
            throw new BusinessException("不支持的文件类型");
        }

        String fileName = fileStorageService.storeFile(file);
        return ResponseEntity.ok(fileName);
    }
}