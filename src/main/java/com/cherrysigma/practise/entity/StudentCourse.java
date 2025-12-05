package src.main.java.com.cherrysigma.practise.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class StudentCourse {
    private Long id;
    private Long studentId;           // 对应 users 表的 id
    private Long courseId;            // 对应课程表的 id
    private LocalDateTime joinTime;   // 加入时间
    private String status;            // active、dropped、completed 等
    private BigDecimal grade;         // 可为空，记录成绩
}
