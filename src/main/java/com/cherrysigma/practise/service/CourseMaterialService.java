package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dao.CourseMaterialMapper;
import com.cherrysigma.practise.dto.CourseMaterialDto;
import com.cherrysigma.practise.entity.CourseMaterial;
import com.cherrysigma.practise.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CourseMaterialService {

    @Autowired
    private CourseMaterialMapper courseMaterialMapper;

    @Autowired
    private FileStorageService fileStorageService;

    @Autowired
    private CourseService courseService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    public CourseMaterial save(CourseMaterial material) {
        courseMaterialMapper.insert(material);
        return material;
    }

    public CourseMaterialDto findById(Long id) {
        CourseMaterial material = courseMaterialMapper.findById(id);
        if (material == null) {
            throw new BusinessException("课程资料不存在");
        }
        return CourseMaterialDto.fromEntity(material);
    }

    public List<CourseMaterialDto> findVisibleByCourseId(Long courseId) {
        return courseMaterialMapper.findVisibleByCourseId(courseId).stream()
                .map(CourseMaterialDto::fromEntity)
                .collect(Collectors.toList());
    }

    public List<CourseMaterialDto> findAllByCourseId(Long courseId) {
        return courseMaterialMapper.findAllByCourseId(courseId).stream()
                .map(CourseMaterialDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseMaterialDto create(Long courseId, Integer userId, String title, String description,
                                    String filePath, String fileName, String fileType,
                                    Long fileSize, Boolean isVisible, Integer sortOrder) {

        // Create new material entity
        CourseMaterial material = new CourseMaterial();
        material.setCourseId(courseId);
        material.setTitle(title);
        material.setDescription(description);
        material.setFilePath(filePath);
        material.setFileName(fileName);
        material.setFileSize(fileSize);
        material.setFileType(fileType);
        material.setUploadTime(LocalDateTime.now());
        material.setUploadUserId(Long.valueOf(userId));
        material.setDownloadCount(0);
        material.setIsVisible(isVisible);
        material.setSortOrder(sortOrder);

        // Save to database
        save(material);

        return CourseMaterialDto.fromEntity(material);
    }

    public List<CourseMaterialDto> findAllByUploaderId(Integer uploaderId) {
        List<CourseMaterial> materials = courseMaterialMapper.findAllByUploaderId(uploaderId);
        return materials.stream()
                .map(CourseMaterialDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public CourseMaterialDto uploadMaterial(MultipartFile file, Long courseId, String title,
                                           String description, Long userId) {
        // Validate file size
        final long MAX_FILE_SIZE = 25 * 1024 * 1024; // 25MB
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小超过限制，最大允许25MB");
        }

        // Store the file
        String fileName = fileStorageService.storeFile(file);
        String filePath = fileName; // The path is just the filename as returned by fileStorageService

        // Create material entity
        CourseMaterial material = new CourseMaterial();
        material.setCourseId(courseId);
        material.setTitle(title);
        material.setDescription(description);
        material.setFileName(file.getOriginalFilename());
        material.setFilePath(filePath);
        material.setFileSize(file.getSize());
        material.setFileType(file.getContentType());
        material.setUploadTime(LocalDateTime.now());
        material.setUploadUserId(userId);
        material.setDownloadCount(0);
        material.setIsVisible(true);
        material.setSortOrder(0);

        // Save to database
        save(material);

        return CourseMaterialDto.fromEntity(material);
    }

    @Transactional
    public void incrementDownloadCount(Long id) {
        courseMaterialMapper.incrementDownloadCount(id);
    }

    @Transactional
    public CourseMaterialDto update(Long id, String title, String description, Boolean isVisible, Integer sortOrder) {
        CourseMaterial material = courseMaterialMapper.findById(id);
        if (material == null) {
            throw new BusinessException("课程资料不存在");
        }

        material.setTitle(title);
        material.setDescription(description);
        material.setIsVisible(isVisible);
        material.setSortOrder(sortOrder);

        courseMaterialMapper.update(material);
        return CourseMaterialDto.fromEntity(material);
    }

    @Transactional
    public void delete(Long id) {
        CourseMaterial material = courseMaterialMapper.findById(id);
        if (material == null) {
            throw new BusinessException("课程资料不存在");
        }

        // Delete file from storage
        try {
            Files.deleteIfExists(Paths.get(uploadDir).resolve(material.getFilePath()));
        } catch (Exception e) {
            // Log error but continue with database deletion
            System.err.println("Error deleting file: " + e.getMessage());
        }

        // Delete from database
        courseMaterialMapper.deleteById(id);
    }

    @Transactional
    public void deleteByCourse(Long courseId) {
        // Get all materials for this course
        List<CourseMaterial> materials = courseMaterialMapper.findAllByCourseId(courseId);

        // Delete each file from storage
        for (CourseMaterial material : materials) {
            try {
                Files.deleteIfExists(Paths.get(uploadDir).resolve(material.getFilePath()));
            } catch (Exception e) {
                // Log error but continue
                System.err.println("Error deleting file: " + e.getMessage());
            }
        }

        // Delete all materials from database
        courseMaterialMapper.deleteByCourseId(courseId);
    }
    @Transactional
    public CourseMaterialDto updateFileName(Long id, String fileName) {
        CourseMaterial material = courseMaterialMapper.findById(id);
        if (material == null) {
            throw new BusinessException("课程资料不存在");
        }

        material.setFileName(fileName);
        courseMaterialMapper.updateFileName(id, fileName);
        return CourseMaterialDto.fromEntity(material);
    }

    /**
     * Loads a file from the file system as a Spring Resource object
     * @param filePath The path to the file
     * @return Resource object representing the file
     */
    public Resource loadFileAsResource(String filePath) {
        try {
            java.nio.file.Path path = java.nio.file.Paths.get(filePath).normalize();
            Resource resource = new org.springframework.core.io.UrlResource(path.toUri());

            if (resource.exists()) {
                return resource;
            } else {
                throw new BusinessException("文件不存在: " + filePath);
            }
        } catch (Exception ex) {
            throw new BusinessException("无法加载文件: " + filePath, ex);
        }
    }

}