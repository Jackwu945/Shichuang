package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.CourseDTO;
import com.cherrysigma.practise.entity.StudentFavoriteCourse;
import com.cherrysigma.practise.service.StudentCourseService;
import com.cherrysigma.practise.service.StudentFavoriteService;
import com.cherrysigma.practise.util.JwtUtil;
import com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollController {

    @Autowired
    private StudentFavoriteService studentFavoriteService;

    @Autowired
    private StudentCourseService studentCourseService;

    /**
     * Check if a student is enrolled in a specific course
     */
    @GetMapping("/student/status/{courseId}")
    public ResultVO<Boolean> checkEnrollmentStatus(@PathVariable Long courseId,
                                                 @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }
        Boolean isEnrolled = studentCourseService.isStudentEnrolled(userId.longValue(), courseId);
        return ResultVO.success(isEnrolled);
    }

    /**
     * Check if a student has favorited a specific course
     */
    @GetMapping("/student/fav/status/{courseId}")
    public ResultVO<Boolean> checkFavoriteStatus(@PathVariable Long courseId,
                                               @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }
        // Implement this method in StudentFavoriteService
        List<StudentFavoriteCourse> favorites = studentFavoriteService.getFavoritesByStudent(userId.longValue());
        Boolean isFavorite = favorites.stream()
                .anyMatch(favorite -> favorite.getCourse_id().equals(courseId));
        return ResultVO.success(isFavorite);
    }

    /**
     * Enroll a student in a course
     */
    @PostMapping("/enroll/{courseId}")
    public ResultVO<Void> enrollCourse(@PathVariable Long courseId,
                                     @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }
        boolean success = studentCourseService.enrollStudent(userId.longValue(), courseId);
        if (success) {
            return ResultVO.success(null);
        } else {
            return ResultVO.fail("选课失败", errors);
        }
    }

    /**
     * Remove a course from student's favorites
     */
    @DeleteMapping("/student/fav/{courseId}")
    public ResultVO<Boolean> removeFavorite(@PathVariable Long courseId,
                                       @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }
        boolean success = studentFavoriteService.removeFavorite(userId.longValue(), courseId.intValue());
        if (success) {
            return ResultVO.success(true);
        } else {
            return ResultVO.fail("取消收藏失败", errors);
        }
    }

    /**
     * Add a course to student's favorites
     */
    @PostMapping("/student/fav/add/{courseId}")
    public ResultVO<Boolean> addFavorite(@PathVariable Long courseId,
                                    @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }
        boolean success = studentFavoriteService.addFavorite(userId.longValue(), courseId);
        if (success) {
            return ResultVO.success(true);
        } else {
            return ResultVO.fail("添加收藏失败", errors);
        }
    }
    /**
     * Get all favorite courses for a student
     */
    @GetMapping("/student/fav")
    public ResultVO<List<CourseDTO>> getFavoritesByStudent(
            @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }
        List<CourseDTO> favorites = studentFavoriteService.getFavoriteCoursesWithDetails(userId.longValue());
        return ResultVO.success(favorites);
    }
    /**
     * Get all courses for a student
     */
    @GetMapping("/student/courses")
    public ResultVO<List<CourseDTO>> getStudentCourses(
            @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问", errors);
        }

        List<CourseDTO> coursesWithDetails = studentCourseService.getEnrolledCoursesWithDetails(userId.longValue());
        return ResultVO.success(coursesWithDetails);
    }
}