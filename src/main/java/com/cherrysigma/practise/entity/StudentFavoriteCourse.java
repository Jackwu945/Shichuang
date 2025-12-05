package src.main.java.com.cherrysigma.practise.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentFavoriteCourse {
    private Long id;
    private Long student_id;
    private Long course_id;
    private LocalDateTime favoriteTime;
}
