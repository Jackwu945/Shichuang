package src.main.java.com.cherrysigma.practise.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentFavoriteCourseDTO {
    private Long id;
    private Long studentId;
    private String studentName;         // 可选
    private Long courseId;
    private String courseTitle;         // 可选
    private LocalDateTime favoriteTime;
}
