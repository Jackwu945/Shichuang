package com.cherrysigma.practise.dao;

import com.cherrysigma.practise.dto.CourseDTO;
import com.cherrysigma.practise.entity.StudentCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentCourseMapper {
    int insert(StudentCourse studentCourse);

    StudentCourse selectById(Long id);

    List<StudentCourse> selectByStudentId(Long studentId);

    int deleteById(Long id);
    int countStudentsByCourseId(@Param("courseId") Integer courseId);
    List<CourseDTO> selectCoursesWithDetailsByStudentId(@Param("studentId") Long studentId);
}
