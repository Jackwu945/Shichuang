package com.cherrysigma.practise.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentFavoriteCourse {
    private Long id;
    private Long studentId;
    private Long courseId;
    private LocalDateTime favoriteTime;
}
