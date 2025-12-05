package src.main.java.com.cherrysigma.practise.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import src.main.java.com.cherrysigma.practise.entity.Problem;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface ProblemMapper extends BaseMapper<Problem> {

    List<Problem> selectProblemList(@Param("param") Map<String, Object> param);

    List<Problem> getAllProblems();

    List<Problem> getProblemsByCourseId(@Param("courseId") Long courseId);

    List<Problem> getProblemsByTeacherId(@Param("teacherId") Long teacherId);

    @Select("SELECT p.*, c.course_name as courseName, u.username as teacherName " +
            "FROM problems p " +
            "LEFT JOIN course c ON p.course_id = c.id " +
            "LEFT JOIN users u ON p.teacher_id = u.id " +
            "WHERE p.deleted = 0")
    List<Map<String, Object>> getProblemWithDetails();

    @Select("SELECT COUNT(*) FROM problems WHERE course_id = #{courseId} AND deleted = 0")
    Integer countProblemsByCourse(@Param("courseId") Long courseId);

    @Select("SELECT COUNT(*) FROM problems WHERE teacher_id = #{teacherId} AND deleted = 0")
    Integer countProblemsByTeacher(@Param("teacherId") Long teacherId);
}