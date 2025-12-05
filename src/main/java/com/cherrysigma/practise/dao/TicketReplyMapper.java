package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.TicketReply;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TicketReplyMapper {
    // Insert a new reply

    // Insert a new reply
    @Insert("INSERT INTO ticket_reply (ticket_id, user_id, content, create_time, update_time, status) " +
            "VALUES (#{ticketId}, #{userId}, #{content}, #{createTime}, #{updateTime}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(TicketReply reply);

    // Retrieve all replies for a specific ticket
    List<TicketReply> selectByTicketId(@Param("ticketId") Integer ticketId);

    // Update a reply
    int update(TicketReply reply);

    // Delete a reply by its ID
    int deleteById(@Param("id") Integer id);
}