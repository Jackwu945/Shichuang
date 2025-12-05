package src.main.java.com.cherrysigma.practise.service;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    String storeFile(MultipartFile file);
    void deleteFile(String path);
    Resource loadAsResource(String path);
}

