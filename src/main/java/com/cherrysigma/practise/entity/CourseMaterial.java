package src.main.java.com.cherrysigma.practise.entity;

import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CourseMaterial {
    private Long id;

    private Long courseId;

    private String title;

    private String description;

    private String fileName;

    private String filePath;

    private Long fileSize;

    private String fileType;

    private LocalDateTime uploadTime;

    private Long uploadUserId;

    private Integer downloadCount;

    private Boolean isVisible;

    private Integer sortOrder;

    private Course course;

    private User uploader;
}