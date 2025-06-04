package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.AnnouncementDTO;
import com.cherrysigma.practise.entity.Announcement;
import com.cherrysigma.practise.service.AnnouncementService;
import com.cherrysigma.practise.vo.ResultVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    // All authenticated users can access this endpoint
    @GetMapping("/active")
    public ResponseEntity<ResultVO<List<Announcement>>> getAllActiveAnnouncements() {
        List<Announcement> announcements = announcementService.getAllActiveAnnouncements();
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResultVO<Announcement>> getAnnouncementById(@PathVariable Integer id) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
    @GetMapping
    public ResponseEntity<ResultVO<List<Announcement>>> getAllAnnouncements() {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
    @PostMapping
    public ResponseEntity<ResultVO<Announcement>> createAnnouncement(@Valid @RequestBody AnnouncementDTO announcementDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = (Integer) authentication.getPrincipal();

        Announcement announcement = announcementService.createAnnouncement(announcementDTO, userId);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
    @PutMapping("/{id}")
    public ResponseEntity<ResultVO<Announcement>> updateAnnouncement(
            @PathVariable Integer id,
            @Valid @RequestBody AnnouncementDTO announcementDTO) {
        Announcement announcement = announcementService.updateAnnouncement(id, announcementDTO);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
    @DeleteMapping("/{id}")
    public ResponseEntity<ResultVO<String>> deleteAnnouncement(@PathVariable Integer id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok(ResultVO.success("公告删除成功"));
    }
}