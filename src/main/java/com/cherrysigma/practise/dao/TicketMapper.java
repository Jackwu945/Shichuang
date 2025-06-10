package com.cherrysigma.practise.dao;

import com.cherrysigma.practise.entity.Ticket;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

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
}