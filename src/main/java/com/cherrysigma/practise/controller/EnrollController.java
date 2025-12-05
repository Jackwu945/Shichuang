package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.dto.CourseDTO;
import src.main.java.com.cherrysigma.practise.entity.StudentCourse;
import src.main.java.com.cherrysigma.practise.entity.StudentFavoriteCourse;
import src.main.java.com.cherrysigma.practise.service.StudentCourseService;
import src.main.java.com.cherrysigma.practise.service.StudentFavoriteService;
import src.main.java.com.cherrysigma.practise.util.JwtUtil;
import src.main.java.com.cherrysigma.practise.vo.ResultVO;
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
     * 查询学生是否已选修某课程
     */
    @GetMapping("/student/status/{courseId}")
    public ResultVO<Boolean> checkEnrollmentStatus(@PathVariable Long courseId,
                                                 @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }
        Boolean isEnrolled = studentCourseService.isStudentEnrolled(userId.longValue(), courseId);
        return ResultVO.success(isEnrolled);
    }

    /**
     * 检查学生是否已收藏某课程
     */
    @GetMapping("/student/fav/status/{courseId}")
    public ResultVO<Boolean> checkFavoriteStatus(@PathVariable Long courseId,
                                               @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }

        try {
            List<StudentFavoriteCourse> favorites = studentFavoriteService.getFavoritesByStudent(userId.longValue());

            // 添加空值安全检查
            Boolean isFavorite = favorites.stream()
                    .filter(favorite -> favorite != null && favorite.getCourse_id() != null)
                    .anyMatch(favorite -> favorite.getCourse_id().equals(courseId));

            return ResultVO.success(isFavorite);
        } catch (Exception e) {
            // 记录异常日志
            System.err.println("检查收藏状态失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.success(false); // 出错时返回未收藏
        }
    }

    /**
     * 学生选修课程
     */
    @PostMapping("/enroll/{courseId}")
    public ResultVO<Void> enrollCourse(@PathVariable Long courseId,
                                     @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }
        boolean success = studentCourseService.enrollStudent(userId.longValue(), courseId);
        if (success) {
            return ResultVO.success(null);
        } else {
            return ResultVO.fail("选课失败");
        }
    }

    /**
     * 学生退出课程
     */
    @DeleteMapping("/unenroll/{courseId}")
    public ResultVO<Void> unenrollFromCourse(@PathVariable Long courseId,
                                             @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }
        boolean success = studentCourseService.unenrollStudent(userId.longValue(), courseId);
        if (success) {
            return ResultVO.success(null);
        } else {
            return ResultVO.fail("退课失败");
        }
    }

    /**
     * 删除学生收藏的课程
     */
    @DeleteMapping("/student/fav/{courseId}")
    public ResultVO<Boolean> removeFavorite(@PathVariable Long courseId,
                                       @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }

        try {
            boolean success = studentFavoriteService.removeFavorite(userId.longValue(), courseId.intValue());
            if (success) {
                return ResultVO.success(true);
            } else {
                return ResultVO.fail("取消收藏失败");
            }
        } catch (Exception e) {
            System.err.println("取消收藏失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.fail("取消收藏失败: " + e.getMessage());
        }
    }

    /**
     * 增加学生收藏的课程
     */
    @PostMapping("/student/fav/add/{courseId}")
    public ResultVO<Boolean> addFavorite(@PathVariable Long courseId,
                                    @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }

        try {
            boolean success = studentFavoriteService.addFavorite(userId.longValue(), courseId);
            if (success) {
                return ResultVO.success(true);
            } else {
                return ResultVO.fail("添加收藏失败");
            }
        } catch (Exception e) {
            System.err.println("添加收藏失败: " + e.getMessage());
            e.printStackTrace();
            return ResultVO.fail("添加收藏失败: " + e.getMessage());
        }
    }

    /**
     * 获取学生收藏的课程列表
     */
    @GetMapping("/student/fav")
    public ResultVO<List<CourseDTO>> getFavoritesByStudent(
            @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }
        List<CourseDTO> favorites = studentFavoriteService.getFavoriteCoursesWithDetails(userId.longValue());
        return ResultVO.success(favorites);
    }
    /**
     * 获取学生选修的课程列表
     */
    @GetMapping("/student/courses")
    public ResultVO<List<CourseDTO>> getStudentCourses(
            @RequestHeader("Authorization") String token) {
        Integer userId = JwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResultVO.fail("未授权访问");
        }

        List<CourseDTO> coursesWithDetails = studentCourseService.getEnrolledCoursesWithDetails(userId.longValue());
        return ResultVO.success(coursesWithDetails);
    }
}