// TicketController.java
package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.TicketCreateDTO;
import com.cherrysigma.practise.entity.Ticket;
import com.cherrysigma.practise.service.TicketService;
import com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    @PostMapping
    public ResponseEntity<ResultVO<Map<String, Object>>> createTicket(@RequestBody TicketCreateDTO dto) {
        Ticket ticket = ticketService.createTicket(dto);
        Map<String, Object> data = new HashMap<>();
        data.put("ticketId", ticket.getId());
        data.put("createTime", ticket.getCreateTime());
        return ResponseEntity.ok(ResultVO.success(data));
    }
}
