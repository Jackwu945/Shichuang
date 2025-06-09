package com.cherrysigma.practise.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO implements Serializable {
    private Integer id;
    private String courseCode;
    private String courseName;
    private Integer teacherId;
    private String teacherName; // For displaying teacher's name
    private Integer credit;
    private Integer capacity;
    private String schedule;
    private String location;
    private String semester;
    private String description;
    private Boolean isActive;
    private String imageUrl; // URL for course image
}