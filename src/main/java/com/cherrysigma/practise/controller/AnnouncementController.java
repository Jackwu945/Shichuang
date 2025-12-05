package src.main.java.com.cherrysigma.practise.controller;
            
import src.main.java.com.cherrysigma.practise.dto.AnnouncementDTO;
import src.main.java.com.cherrysigma.practise.service.AnnouncementService;
import src.main.java.com.cherrysigma.practise.util.JwtUtil;
import src.main.java.com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static src.main.java.com.cherrysigma.practise.util.JwtUtil.getUserIdFromToken;
import static src.main.java.com.cherrysigma.practise.util.JwtUtil.getRoleFromToken;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping
    public ResponseEntity<ResultVO<List<AnnouncementDTO>>> getAllAnnouncements(
            @RequestHeader("Authorization") String token) {
        try {
            // Extract user ID from token to verify it's valid
            Integer userId = getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(ResultVO.fail("未授权访问"));
            }

            List<AnnouncementDTO> announcements = announcementService.getAllAnnouncementsDTO();
            return ResponseEntity.ok(ResultVO.success(announcements));
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("获取公告失败: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResultVO<AnnouncementDTO>> getAnnouncementById(
            @PathVariable Integer id,
            @RequestHeader("Authorization") String token) {
        try {
            // Extract user ID from token to verify it's valid
            Integer userId = getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(ResultVO.fail("未授权访问"));
            }

            AnnouncementDTO announcement = announcementService.getAnnouncementDTOById(id);
            if (announcement != null) {
                return ResponseEntity.ok(ResultVO.success(announcement));
            } else {
                return ResponseEntity.ok(ResultVO.fail("未找到此公告"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("获取公告失败: " + e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<ResultVO<Integer>> createAnnouncement(
            @RequestBody @Validated AnnouncementDTO announcementDTO,
            @RequestHeader("Authorization") String token) {
        try {
            // Extract user ID and role from token
            Integer userId = getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(ResultVO.fail("未授权访问"));
            }

            String role = getRoleFromToken(token);
            if (!"teacher".equals(role) && !"MANAGER".equals(role)) {
                return ResponseEntity.ok(ResultVO.fail("权限不足，无法创建公告"));
            }

            // Get username from token
            String username = JwtUtil.validateToken(token).getUsername();
            Integer id = announcementService.createAnnouncement(announcementDTO, username);
            return ResponseEntity.ok(ResultVO.success(id));
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("创建公告失败: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<ResultVO<Boolean>> updateAnnouncement(
            @PathVariable Integer id,
            @RequestBody @Validated AnnouncementDTO announcementDTO,
            @RequestHeader("Authorization") String token) {
        try {
            // Extract user ID and role from token
            Integer userId = getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(ResultVO.fail("未授权访问"));
            }

            String role = getRoleFromToken(token);
            if (!"teacher".equals(role) && !"MANAGER".equals(role)) {
                return ResponseEntity.ok(ResultVO.fail("权限不足，无法更新公告"));
            }

            announcementDTO.setId(id);
            boolean updated = announcementService.updateAnnouncement(announcementDTO);
            if (updated) {
                return ResponseEntity.ok(ResultVO.success(true));
            } else {
                return ResponseEntity.ok(ResultVO.fail("未找到此公告或更新失败"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("更新公告失败: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResultVO<Boolean>> deleteAnnouncement(
            @PathVariable Integer id,
            @RequestHeader("Authorization") String token) {
        try {
            // Extract user ID and role from token
            Integer userId = getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(ResultVO.fail("未授权访问"));
            }

            String role = getRoleFromToken(token);
            if (!"teacher".equals(role)) {
                return ResponseEntity.ok(ResultVO.fail("权限不足，只有管理员可以删除公告"));
            }

            boolean deleted = announcementService.deleteAnnouncement(id);
            if (deleted) {
                return ResponseEntity.ok(ResultVO.success(true));
            } else {
                return ResponseEntity.ok(ResultVO.fail("未找到此公告或删除失败"));
            }
        } catch (Exception e) {
            return ResponseEntity.ok(ResultVO.fail("删除公告失败: " + e.getMessage()));
        }
    }
}