package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.dto.CourseDTO;
import src.main.java.com.cherrysigma.practise.entity.StudentCourse;
import org.apache.ibatis.annotations.Delete;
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

    /**
     * 删除学生选课记录
     * @param studentId 学生ID
     * @param courseId 课程ID
     * @return 受影响的行数
     */
    @Delete("DELETE FROM student_course WHERE student_id = #{studentId} AND course_id = #{courseId}")
    int deleteStudentCourseRecord(@Param("studentId") Long studentId, @Param("courseId") Long courseId);
}
