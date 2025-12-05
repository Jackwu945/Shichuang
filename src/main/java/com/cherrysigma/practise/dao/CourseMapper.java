package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper {

    // 添加新课程
    int insert(Course course);

    // 更新课程信息
    int update(Course course);

    // 删除课程
    int delete(Integer id);

    // 根据ID查询课程
    Course selectById(Integer id);

    // 查询所有课程
    List<Course> selectAll();

    // 根据课程编号查询课程
    Course selectByCourseCode(String courseCode);

    // 根据教师ID查询课程
    List<Course> selectByTeacherId(Integer teacherId);

    // 查询所有活跃的课程
    List<Course> selectActiveOnly();

    // 根据学期查询课程
    List<Course> selectBySemester(String semester);

    // 通过关键字搜索课程（课程名称或描述）
    List<Course> search(String keyword);

    // 检查课程编号是否已存在
    int countByCourseCode(String courseCode);

    List<Integer> findCourseIdsByTeacherId(Integer teacherId);

    String findNameById(Integer courseId);

    // 更新课程状态
    int updateStatus(@Param("id") Integer id, @Param("isActive") Boolean isActive);
}