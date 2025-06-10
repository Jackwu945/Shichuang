package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dao.TicketMapper;
import com.cherrysigma.practise.dto.TicketCreateDTO;
import com.cherrysigma.practise.entity.Ticket;
import com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class TicketService {
    @Autowired
    private TicketMapper ticketMapper;

    @Transactional
    public Ticket createTicket(TicketCreateDTO dto) {
        // 创建工单实体
        Ticket ticket = new Ticket();
        ticket.setStudentId(dto.getStudentId());
        ticket.setCourseId(dto.getCourseId());
        ticket.setTitle(dto.getTitle());
        ticket.setContent(dto.getContent());
        
        // 处理附件（将List转为字符串存储）
        if (dto.getAttachments() != null && !dto.getAttachments().isEmpty()) {
            ticket.setAttachments(String.join(",", dto.getAttachments()));
        }
        
        // 设置默认值
        ticket.setStatus(0); // 0表示未解决
        ticket.setPriority(0); // 0表示普通优先级
        ticket.setCreateTime(LocalDateTime.now());
        ticket.setUpdateTime(LocalDateTime.now());
        
        // 插入数据库
        ticketMapper.insert(ticket);
        
        return ticket;
    }
}