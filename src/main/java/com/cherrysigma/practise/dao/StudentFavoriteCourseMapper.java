package com.cherrysigma.practise.dao;

import com.cherrysigma.practise.dto.CourseDTO;
import com.cherrysigma.practise.entity.StudentFavoriteCourse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentFavoriteCourseMapper {
    int insert(StudentFavoriteCourse favorite);

    List<StudentFavoriteCourse> selectByStudentId(Long studentId);

    int deleteByStudentAndCourse(Long studentId, Integer courseId);

    int countFavoritesByCourseId(@Param("courseId") Integer courseId);
    List<CourseDTO> selectFavoriteCoursesWithDetailsByStudentId(@Param("studentId") Long studentId);
}
