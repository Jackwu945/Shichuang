package com.cherrysigma.practise.dao;

import com.cherrysigma.practise.entity.TicketReply;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface TicketReplyMapper {
    int insert(TicketReply reply);
}