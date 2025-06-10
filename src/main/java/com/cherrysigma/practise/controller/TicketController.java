package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.TicketDTO;
import com.cherrysigma.practise.entity.Ticket;
import com.cherrysigma.practise.service.TicketService;
import com.cherrysigma.practise.util.JwtUtil;
import com.cherrysigma.practise.vo.ResultVO;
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
    public ResponseEntity<ResultVO<List<TicketDTO>>> getAllTickets(
            @RequestParam(required = false) String status,
            @RequestHeader("Authorization") String token) {
        // Extract user ID from token
        Integer userId = JwtUtil.getUserIdFromToken(token);

        // Use the extracted userId to get tickets
        List<TicketDTO> tickets = ticketService.getTickets(status, userId);
        return ResponseEntity.ok(ResultVO.success(tickets));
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
        // Only admin or staff can update status
        String role = JwtUtil.getRoleFromToken(token);

        boolean updated = ticketService.updateTicketStatus(id, status, role);
        if (updated) {
            return ResponseEntity.ok(ResultVO.success("工单状态更新成功"));
        } else {
            return ResponseEntity.ok(ResultVO.fail("工单状态更新失败，可能无权限或工单不存在"));
        }
    }
}