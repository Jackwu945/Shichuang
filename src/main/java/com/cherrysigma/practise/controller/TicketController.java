package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.dto.TicketDTO;
import src.main.java.com.cherrysigma.practise.entity.Ticket;
import src.main.java.com.cherrysigma.practise.service.TicketService;
import src.main.java.com.cherrysigma.practise.util.JwtUtil;
import src.main.java.com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    public ResponseEntity<ResultVO<Map<String, Object>>> createTicket(
            @RequestBody TicketDTO dto,
            @RequestHeader("Authorization") String token) {

        // Extract user ID from token
        Integer userId = JwtUtil.getUserIdFromToken(token);
        dto.setUserId(userId);

        Ticket ticket = ticketService.createTicket(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("ticketId", ticket.getId());
        data.put("createTime", ticket.getCreateTime());
        return ResponseEntity.ok(ResultVO.success(data));
    }

    @GetMapping
    public ResponseEntity<ResultVO<List<TicketDTO>>> getUserAllTickets(
            @RequestParam(required = false) String status,
            @RequestHeader("Authorization") String token) {
        // Extract user ID from token
        Integer userId = JwtUtil.getUserIdFromToken(token);

        // Use the extracted userId to get tickets
        List<TicketDTO> tickets = ticketService.getTicketsByStudentId(userId);
        return ResponseEntity.ok(ResultVO.success(tickets));
    }

    @GetMapping("/teacher")
    public ResponseEntity<ResultVO<List<TicketDTO>>> getTeacherTickets(
            @RequestParam(required = false) String status,
            @RequestHeader("Authorization") String token) {
        // Extract user ID and role from token
        Integer userId = JwtUtil.getUserIdFromToken(token);
        String role = JwtUtil.getRoleFromToken(token);

        // Verify the user is a teacher/staff
        if (!"teacher".equals(role)) {
            return ResponseEntity.ok(ResultVO.fail("无权限访问"));
        }

        // Get all tickets assigned to courses taught by this teacher
        List<TicketDTO> tickets = ticketService.getTicketsByTeacherId(userId);
        return ResponseEntity.ok(ResultVO.success(tickets));
    }

    @GetMapping("/{id}/replies")
    public ResponseEntity<ResultVO<List<Map<String, Object>>>> getTicketReplies(
            @PathVariable Integer id,
            @RequestHeader("Authorization") String token) {
        // Extract user ID from token
        Integer userId = JwtUtil.getUserIdFromToken(token);

        // Fetch replies for the ticket
        List<Map<String, Object>> replies = ticketService.getRepliesByTicketId(id, userId);

        if (replies != null && !replies.isEmpty()) {
            return ResponseEntity.ok(ResultVO.success(replies));
        } else {
            return ResponseEntity.ok(ResultVO.fail("未找到相关回复或工单不存在"));
        }
    }

    @PostMapping("/{id}/reply")
    public ResponseEntity<ResultVO<String>> replyToTicket(
            @PathVariable Integer id,
            @RequestBody Map<String, String> replyData,
            @RequestHeader("Authorization") String token) {
        // Extract user ID and role from token
        Integer userId = JwtUtil.getUserIdFromToken(token);
        String role = JwtUtil.getRoleFromToken(token);

        // Verify the user is a teacher/staff
        if (!"teacher".equals(role)) {
            return ResponseEntity.ok(ResultVO.fail("无权限回复"));
        }

        String content = replyData.get("content");
        String status = replyData.getOrDefault("status", "1"); // Default to "replied" status

        boolean replied = ticketService.replyToTicket(id, userId, content, status);
        if (replied) {
            return ResponseEntity.ok(ResultVO.success("回复成功"));
        } else {
            return ResponseEntity.ok(ResultVO.fail("回复失败，工单可能不存在或已关闭"));
        }
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<ResultVO<TicketDTO>> getTicketById(@PathVariable Integer id) {
        TicketDTO ticket = ticketService.getTicketById(id);
        if (ticket != null) {
            return ResponseEntity.ok(ResultVO.success(ticket));
        } else {
            return ResponseEntity.ok(ResultVO.fail("工单不存在"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResultVO<String>> updateTicket(
            @PathVariable Integer id,
            @RequestBody TicketDTO dto,
            @RequestHeader("Authorization") String token) {
        // Ensure user has permission to update
        String role = JwtUtil.getRoleFromToken(token);
        Integer userId = JwtUtil.getUserIdFromToken(token);

        boolean updated = ticketService.updateTicket(id, dto, userId, role);
        if (updated) {
            return ResponseEntity.ok(ResultVO.success("工单更新成功"));
        } else {
            return ResponseEntity.ok(ResultVO.fail("工单更新失败，可能无权限或工单不存在"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResultVO<String>> deleteTicket(
            @PathVariable Integer id,
            @RequestHeader("Authorization") String token) {
        // Ensure user has permission to delete
        String role = JwtUtil.getRoleFromToken(token);
        Integer userId = JwtUtil.getUserIdFromToken(token);

        boolean deleted = ticketService.deleteTicket(id, userId, role);
        if (deleted) {
            return ResponseEntity.ok(ResultVO.success("工单删除成功"));
        } else {
            return ResponseEntity.ok(ResultVO.fail("工单删除失败，可能无权限或工单不存在"));
        }
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ResultVO<String>> updateTicketStatus(
            @PathVariable Integer id,
            @RequestParam String status,
            @RequestHeader("Authorization") String token) {
        // Only teacher or staff can update status
        String role = JwtUtil.getRoleFromToken(token);

        boolean updated = ticketService.updateTicketStatus(id, status, role);
        if (updated) {
            return ResponseEntity.ok(ResultVO.success("工单状态更新成功"));
        } else {
            return ResponseEntity.ok(ResultVO.fail("工单状态更新失败，可能无权限或工单不存在"));
        }
    }
}