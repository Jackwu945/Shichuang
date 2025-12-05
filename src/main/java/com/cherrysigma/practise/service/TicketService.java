package src.main.java.com.cherrysigma.practise.service;

    import src.main.java.com.cherrysigma.practise.dao.CourseMapper;
    import src.main.java.com.cherrysigma.practise.dao.TicketMapper;
    import src.main.java.com.cherrysigma.practise.dao.TicketReplyMapper;
    import src.main.java.com.cherrysigma.practise.dao.UserMapper;
    import src.main.java.com.cherrysigma.practise.dto.TicketDTO;
    import src.main.java.com.cherrysigma.practise.entity.Ticket;
    import src.main.java.com.cherrysigma.practise.entity.TicketReply;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Service;
    import org.springframework.transaction.annotation.Transactional;

    import java.util.*;
    import java.time.LocalDateTime;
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

        // Add reply to ticket_replies table
        TicketReply reply = new TicketReply();
        reply.setTicketId(ticketId);
        reply.setUserId(teacherId);
        reply.setContent(content);
        reply.setCreateTime(new Date());
        reply.setUpdateTime(new Date());
        reply.setStatus(1);
        try {
            ticketReplyMapper.insert(reply);
        }
        catch (Exception e) {
            System.out.println("Error inserting reply: " + e.getMessage());
            e.printStackTrace();
            return false;
        }

        // Update ticket status
        ticket.setStatus(Integer.parseInt(status));
        ticket.setUpdateTime(LocalDateTime.now()); // Changed to LocalDateTime
        int result = ticketMapper.update(ticket); // Note: method should be update, not updateById

        return result > 0;
    }

    @Transactional
    public List<Map<String, Object>> getRepliesByTicketId(Integer ticketId, Integer userId) {
        // Verify the ticket exists and belongs to the user
        Ticket ticket = ticketMapper.selectById(ticketId);
        if (ticket == null || !ticket.getStudentId().equals(userId)) {
            return new ArrayList<>(); // Return empty list if ticket doesn't exist or user doesn't own it
        }

        // Fetch replies from the database
        List<TicketReply> replies = ticketReplyMapper.selectByTicketId(ticketId);

        // Convert replies to a list of maps
        return replies.stream().map(reply -> {
            Map<String, Object> replyMap = new HashMap<>();
            replyMap.put("id", reply.getId());
            replyMap.put("content", reply.getContent());
            replyMap.put("createTime", reply.getCreateTime());
            replyMap.put("teacherName", userMapper.selectNameById(reply.getUserId())); // Fetch teacher name
            return replyMap;
        }).collect(Collectors.toList());
    }

    @Transactional
    public List<TicketDTO> getTicketsByTeacherId(Integer teacherId) {
        // Fetch tickets with student and course names using a JOIN query
        List<Ticket> tickets = ticketMapper.getTicketsWithDetailsByTeacherId(teacherId);
        // Convert to DTOs
        return tickets.stream().map(ticket -> {
            TicketDTO dto = convertToDTO(ticket);
            dto.setStudentName(ticket.getStudentName()); // Directly set from query result
            dto.setCourseName(ticket.getCourseName());  // Directly set from query result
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
        dto.setId(ticket.getId());
        dto.setStudentId(ticket.getStudentId());
        dto.setCourseId(ticket.getCourseId());
        dto.setTitle(ticket.getTitle());
        dto.setContent(ticket.getContent());
        dto.setStatus(ticket.getStatus());
        dto.setCreateTime(ticket.getCreateTime());
        dto.setUpdateTime(ticket.getUpdateTime());
        dto.setClosedTime(ticket.getClosedTime());
        dto.setPriority(ticket.getPriority());
        dto.setAttachments(ticket.getAttachments() != null ?
                Arrays.asList(ticket.getAttachments().split(",")) : null);
        dto.setStudentName(ticket.getStudentName());
        dto.setCourseName(ticket.getCourseName());
        return dto;
    }
    }