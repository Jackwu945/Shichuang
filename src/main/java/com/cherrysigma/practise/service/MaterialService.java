package src.main.java.com.cherrysigma.practise.service;

import src.main.java.com.cherrysigma.practise.entity.FileMaterial;
import org.springframework.core.io.Resource;

import java.io.IOException;

public interface MaterialService {

    /**
     * Get file details by id
     */
    FileMaterial getFileDetails(Long id) throws Exception;

    /**
     * Load file as resource
     */
    Resource loadFileAsResource(String filePath) throws IOException;
}