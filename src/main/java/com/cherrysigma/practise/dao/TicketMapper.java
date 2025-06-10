package com.cherrysigma.practise.dao;

import com.cherrysigma.practise.entity.Ticket;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

public interface TicketMapper {
    @Insert("INSERT INTO practise.tickets(student_id, course_id, title, content, attachments, status, priority, create_time) " +
            "VALUES(#{studentId}, #{courseId}, #{title}, #{content}, #{attachments}, 'PENDING', #{priority}, NOW())")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Ticket ticket);

    @Select("SELECT * FROM practise.tickets WHERE id = #{id}")
    Ticket selectById(Integer id);
}

