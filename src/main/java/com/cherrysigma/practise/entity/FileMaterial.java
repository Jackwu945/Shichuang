package src.main.java.com.cherrysigma.practise.entity;

import lombok.Data;

@Data
public class FileMaterial {
    private Long id;
    private String originalName;
    private String filePath;
    private String contentType;
    private Long courseId;
    private Long size;
    // Other necessary fields and getters/setters
}