package com.cherrysigma.practise.service;

import com.cherrysigma.practise.exception.FileStorageException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@ConditionalOnProperty(prefix = "storage", name = "type", havingValue = "local", matchIfMissing = false)
public class FileStorageService implements StorageService {
    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public String storeFile(MultipartFile file) {
        String originalFileName = file.getOriginalFilename() == null ? "" : StringUtils.cleanPath(file.getOriginalFilename());
        String fileExtension = StringUtils.getFilenameExtension(originalFileName);
        String fileName = UUID.randomUUID().toString() +
                (fileExtension != null ? "." + fileExtension : "");
        Path targetLocation = Paths.get(uploadDir).resolve(fileName);
        try {
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            return fileName;
        } catch (IOException ex) {
            throw new FileStorageException("无法存储文件 " + fileName, ex);
        }
    }

    @Override
    public void deleteFile(String path) {
        try {
            Files.deleteIfExists(Paths.get(uploadDir).resolve(path));
        } catch (IOException e) {
            throw new FileStorageException("删除文件失败: " + path, e);
        }
    }

    @Override
    public org.springframework.core.io.Resource loadAsResource(String path) {
        try {
            System.out.println("Loading file from: " + Paths.get(uploadDir).resolve(path).toString());
            java.nio.file.Path resolved = java.nio.file.Paths.get(uploadDir).resolve(path).normalize();
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(resolved.toUri());
            if (resource.exists()) {
                return resource;
            } else {
                throw new FileStorageException("文件不存在: " + path);
            }
        } catch (Exception ex) {
            throw new FileStorageException("无法加载文件: " + path, ex);
        }
    }
}
