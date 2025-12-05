package src.main.java.com.cherrysigma.practise.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StudentCourseDTO {
    private Long id;
    private Long studentId;
    private String studentName;        // 可选，前端展示用
    private Long courseId;
    private String courseTitle;        // 可选，前端展示用
    private LocalDateTime joinTime;
    private String status;
    private BigDecimal grade;
}
