package com.cherrysigma.practise.service;

    import com.cherrysigma.practise.dao.CourseMapper;
    import com.cherrysigma.practise.dao.TicketMapper;
    import com.cherrysigma.practise.dao.TicketReplyMapper;
    import com.cherrysigma.practise.dao.UserMapper;
    import com.cherrysigma.practise.dto.TicketDTO;
    import com.cherrysigma.practise.entity.Ticket;
    import com.cherrysigma.practise.entity.TicketReply;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.Date;
    import java.time.LocalDateTime;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Arrays;
    import java.util.stream.Collectors;

@Service
    public class TicketService {
    @Autowired
    private TicketMapper ticketMapper;
    @Autowired
    private CourseMapper courseMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private TicketReplyMapper ticketReplyMapper;

    @Transactional
    public Ticket createTicket(TicketDTO dto) {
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

    public List<TicketDTO> getTickets(String statusStr, Integer studentId) {
        Integer status = null;
        if (statusStr != null && !statusStr.isEmpty()) {
            try {
                status = Integer.parseInt(statusStr);
            } catch (NumberFormatException e) {
                // 默认返回所有状态
            }
        }

        List<Ticket> tickets = ticketMapper.selectByCondition(status, studentId);
        List<TicketDTO> ticketDTOs = new ArrayList<>();

        for (Ticket ticket : tickets) {
            ticketDTOs.add(convertToDTO(ticket));
        }

        return ticketDTOs;
    }

    public TicketDTO getTicketById(Integer id) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            return null;
        }
        return convertToDTO(ticket);
    }

    @Transactional
    public boolean updateTicket(Integer id, TicketDTO dto, Integer userId, String role) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            return false;
        }

        // 只有工单创建者(学生)或管理员/员工可以更新
        if (!ticket.getStudentId().equals(userId) && !("admin".equals(role) || "staff".equals(role))) {
            return false;
        }

        // 更新工单字段
        ticket.setTitle(dto.getTitle());
        ticket.setContent(dto.getContent());

        // 处理附件
        if (dto.getAttachments() != null && !dto.getAttachments().isEmpty()) {
            ticket.setAttachments(String.join(",", dto.getAttachments()));
        }

        ticket.setUpdateTime(LocalDateTime.now());
        // 不允许通过此方法更改状态

        int rows = ticketMapper.update(ticket);
        return rows > 0;
    }

    @Transactional
    public List<TicketDTO> getTicketsByStudentId(Integer studentId) {
        List<Ticket> tickets = ticketMapper.selectByCondition(null, studentId);
        List<TicketDTO> ticketDTOs = new ArrayList<>();

        for (Ticket ticket : tickets) {
            ticketDTOs.add(convertToDTO(ticket));
        }

        return ticketDTOs;
    }

    @Transactional
    public boolean deleteTicket(Integer id, Integer userId, String role) {
        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            return false;
        }

        // 只有工单创建者或管理员可以删除
        if (!ticket.getStudentId().equals(userId) && !"admin".equals(role)) {
            return false;
        }

        int rows = ticketMapper.deleteById(id);
        return rows > 0;
    }

    @Transactional
    public boolean replyToTicket(Integer ticketId, Integer teacherId, String content, String status) {
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null) {
            return false;
        }

        // Verify teacher has access to this course
        List<Integer> courseIds = courseMapper.findCourseIdsByTeacherId(teacherId);
        if (!courseIds.contains(ticket.getCourseId())) {
            return false;
        }

        // Add reply to ticket_replies table
        TicketReply reply = new TicketReply();
        reply.setTicketId(ticketId);
        reply.setUserId(teacherId);
        reply.setContent(content);
        reply.setCreateTime(new Date());
        ticketReplyMapper.insert(reply);

        // Update ticket status
        ticket.setStatus(Integer.parseInt(status));
        ticket.setUpdateTime(LocalDateTime.now()); // Changed to LocalDateTime
        int result = ticketMapper.update(ticket); // Note: method should be update, not updateById

        return result > 0;
    }

    @Transactional
    public List<TicketDTO> getTicketsByTeacherId(Integer teacherId) {
        // Get all courses taught by this teacher
        List<Integer> courseIds = courseMapper.findCourseIdsByTeacherId(teacherId);

        // Get all tickets from these courses
        List<Ticket> tickets = ticketMapper.getTicketsByCourseIds(courseIds);

        // Convert to DTOs and enrich with additional info
        return tickets.stream().map(ticket -> {
            TicketDTO dto = convertToDTO(ticket);
            // Enrich with student and course names
            dto.setStudentName(userMapper.findNameById(ticket.getStudentId()));
            dto.setCourseName(courseMapper.findNameById(ticket.getCourseId()));
            return dto;
        }).collect(Collectors.toList());
    }

    @Transactional
    public boolean updateTicketStatus(Integer id, String statusStr, String role) {
        // 只有管理员或员工可以更新状态
        if (!("admin".equals(role) || "staff".equals(role))) {
            return false;
        }

        Ticket ticket = ticketMapper.selectById(id);
        if (ticket == null) {
            return false;
        }

        try {
            Integer status = Integer.parseInt(statusStr);
            // 检查状态值是否有效 (0: 未解决, 1: 已解决, 2: 无法解决, 3: 已关闭)
            if (status < 0 || status > 3) {
                return false;
            }

            ticket.setStatus(status);
            ticket.setUpdateTime(LocalDateTime.now());

            // 如果状态是"已关闭"，设置关闭时间
            if (status == 3) {
                ticket.setClosedTime(LocalDateTime.now());
            }

            int rows = ticketMapper.update(ticket);
            return rows > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // 将实体转换为DTO
    private TicketDTO convertToDTO(Ticket ticket) {
        TicketDTO dto = new TicketDTO();
        dto.setStudentId(ticket.getStudentId());
        dto.setCourseId(ticket.getCourseId());
        dto.setTitle(ticket.getTitle());
        dto.setContent(ticket.getContent());

        // 将逗号分隔的附件转为List
        if (ticket.getAttachments() != null && !ticket.getAttachments().isEmpty()) {
            dto.setAttachments(Arrays.asList(ticket.getAttachments().split(",")));
        }

        return dto;
    }
    }