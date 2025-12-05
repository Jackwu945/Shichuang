package src.main.java.com.cherrysigma.practise.dto;

        import src.main.java.com.cherrysigma.practise.entity.CourseMaterial;
        import lombok.AllArgsConstructor;
        import lombok.Data;
        import lombok.NoArgsConstructor;

        import java.time.LocalDateTime;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public class CourseMaterialDto {
            private Long id;
            private Long courseId;
            private String courseName;
            private String title;
            private String description;
            private String fileName;
            private String filePath;
            private Long fileSize;
            private String fileType;
            private LocalDateTime uploadTime;
            private Long uploadUserId;
            private String uploaderName;
            private Integer downloadCount;
            private Boolean isVisible;
            private Integer sortOrder;

            public static CourseMaterialDto fromEntity(CourseMaterial material) {
                CourseMaterialDto dto = new CourseMaterialDto();
                dto.setId(material.getId());
                dto.setCourseId(material.getCourseId());
                dto.setTitle(material.getTitle());
                dto.setDescription(material.getDescription());
                dto.setFileName(material.getFileName());
                dto.setFilePath(material.getFilePath());
                dto.setFileSize(material.getFileSize());
                dto.setFileType(material.getFileType());
                dto.setUploadTime(material.getUploadTime());
                dto.setUploadUserId(material.getUploadUserId());
                dto.setDownloadCount(material.getDownloadCount());
                dto.setIsVisible(material.getIsVisible());
                dto.setSortOrder(material.getSortOrder());
                // Add course name if course object exists
                if (material.getCourse() != null) {
                    dto.setCourseName(material.getCourse().getCourseName());
                }
                return dto;
            }
        }