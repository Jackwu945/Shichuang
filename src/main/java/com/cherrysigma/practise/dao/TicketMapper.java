package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface TicketMapper {
    int insert(Ticket ticket);

    Ticket selectById(Integer id);

    List<Ticket> selectByStudentId(Integer studentId);

    List<Ticket> selectByCondition(@Param("status") Integer status, @Param("studentId") Integer studentId);

    int update(Ticket ticket);

    int deleteById(Integer id);

    //update by id
    int updateById(Ticket ticket);

    // In TicketMapper
    List<Ticket> getTicketsByCourseIds(List<Integer> courseIds);

    @Select("""
    SELECT t.*, u.username AS studentName, c.course_name AS courseName
    FROM tickets t
    JOIN users u ON t.student_id = u.id
    JOIN course c ON t.course_id = c.id
    WHERE c.teacher_id = #{teacherId}
""")
    List<Ticket> getTicketsWithDetailsByTeacherId(@Param("teacherId") Integer teacherId);
}