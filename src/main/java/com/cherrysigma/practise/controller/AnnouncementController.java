package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.AnnouncementDTO;
import com.cherrysigma.practise.dto.AnnouncementReviewDTO;
import com.cherrysigma.practise.entity.Announcement;
import com.cherrysigma.practise.service.AnnouncementService;
import com.cherrysigma.practise.vo.ResultVO;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/announcements")
public class AnnouncementController {

//    @Autowired
//    private AnnouncementService announcementService;
//
//    // All authenticated users can access this endpoint
//    @GetMapping("/active")
//    public ResponseEntity<ResultVO<List<Announcement>>> getAllActiveAnnouncements() {
//        List<Announcement> announcements = announcementService.getAllActiveAnnouncements();
//        return ResponseEntity.ok(ResultVO.success(announcements));
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<ResultVO<Announcement>> getAnnouncementById(@PathVariable Integer id) {
//        Announcement announcement = announcementService.getAnnouncementById(id);
//        return ResponseEntity.ok(ResultVO.success(announcement));
//    }
//
//    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
//    @GetMapping
//    public ResponseEntity<ResultVO<List<Announcement>>> getAllAnnouncements() {
//        List<Announcement> announcements = announcementService.getAllAnnouncements();
//        return ResponseEntity.ok(ResultVO.success(announcements));
//    }
//
//    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
//    @PostMapping
//    public ResponseEntity<ResultVO<Announcement>> createAnnouncement(@Valid @RequestBody AnnouncementDTO announcementDTO) {
//        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
//        Integer userId = (Integer) authentication.getPrincipal();
//
//        Announcement announcement = announcementService.createAnnouncement(announcementDTO, userId);
//        return ResponseEntity.ok(ResultVO.success(announcement));
//    }
//
//    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
//    @PutMapping("/{id}")
//    public ResponseEntity<ResultVO<Announcement>> updateAnnouncement(
//            @PathVariable Integer id,
//            @Valid @RequestBody AnnouncementDTO announcementDTO) {
//        Announcement announcement = announcementService.updateAnnouncement(id, announcementDTO);
//        return ResponseEntity.ok(ResultVO.success(announcement));
//    }
//
//    // Only admin users can access this endpoint (enforced by @PreAuthorize in service)
//    @DeleteMapping("/{id}")
//    public ResponseEntity<ResultVO<String>> deleteAnnouncement(@PathVariable Integer id) {
//        announcementService.deleteAnnouncement(id);
//        return ResponseEntity.ok(ResultVO.success("公告删除成功"));
//    }
private static final Logger logger = LoggerFactory.getLogger(AnnouncementController.class);

    @Autowired
    private AnnouncementService announcementService;

    /**
     * 安全地从Authentication中获取用户ID
     */
    private Integer getUserIdFromAuthentication(Authentication authentication) {
        logger.info("开始从Authentication获取用户ID");
        logger.info("Authentication对象: {}", authentication);
        logger.info("Authentication是否已认证: {}", authentication != null ? authentication.isAuthenticated() : "null");

        if (authentication == null) {
            logger.error("Authentication对象为null");
            throw new RuntimeException("Authentication is null");
        }

        Object principal = authentication.getPrincipal();
        logger.info("Principal对象: {}, 类型: {}", principal, principal != null ? principal.getClass() : "null");

        if (principal instanceof Integer) {
            logger.info("Principal是Integer类型: {}", principal);
            return (Integer) principal;
        } else if (principal instanceof String) {
            try {
                Integer userId = Integer.parseInt((String) principal);
                logger.info("Principal是String类型，转换为Integer: {}", userId);
                return userId;
            } catch (NumberFormatException e) {
                logger.error("Principal字符串转换为Integer失败: {}", principal);
                throw new RuntimeException("Invalid user ID format");
            }
        } else {
            logger.error("Principal类型不支持: {}", principal.getClass());
            throw new RuntimeException("Unexpected principal type: " + principal.getClass());
        }
    }

    // ========== 公共接口 ==========

    // 所有用户可以查看已发布的公告
    @GetMapping("/active")
    public ResponseEntity<ResultVO<List<Announcement>>> getAllActiveAnnouncements() {
        logger.info("获取所有活跃公告");
        List<Announcement> announcements = announcementService.getAllActiveAnnouncements();
        logger.info("返回{}条活跃公告", announcements.size());
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    // 根据分类查询已发布的公告
    @GetMapping("/active/category/{category}")
    public ResponseEntity<ResultVO<List<Announcement>>> getActiveAnnouncementsByCategory(@PathVariable String category) {
        logger.info("根据分类获取活跃公告: {}", category);
        List<Announcement> announcements = announcementService.getActiveAnnouncementsByCategory(category);
        logger.info("分类{}返回{}条公告", category, announcements.size());
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResultVO<Announcement>> getAnnouncementById(@PathVariable Integer id) {
        logger.info("获取公告详情: {}", id);
        Announcement announcement = announcementService.getAnnouncementById(id);
        logger.info("返回公告: {}", announcement.getTitle());
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // ========== 学生端接口 ==========

    // 学生创建公告
    @PostMapping("/student")
    public ResponseEntity<ResultVO<Announcement>> createStudentAnnouncement(@Valid @RequestBody AnnouncementDTO announcementDTO) {
        System.out.println("==========================================");
        System.out.println("=== Controller收到学生创建公告请求 ===");
        System.out.println("请求数据: " + announcementDTO);
        System.out.println("标题: " + (announcementDTO != null ? announcementDTO.getTitle() : "null"));
        System.out.println("内容: " + (announcementDTO != null ? announcementDTO.getContent() : "null"));
        System.out.println("分类: " + (announcementDTO != null ? announcementDTO.getCategory() : "null"));
        System.out.println("==========================================");

        logger.info("=== 收到学生创建公告请求 ===");

        try {
            logger.info("请求数据: 标题={}, 分类={}, 内容长度={}",
                    announcementDTO.getTitle(),
                    announcementDTO.getCategory(),
                    announcementDTO.getContent() != null ? announcementDTO.getContent().length() : 0);

            // 从JWT认证信息中获取用户ID
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            Integer userId = getUserIdFromAuthentication(authentication);
            logger.info("创建者用户ID: {}", userId);

            // 调用Service层创建公告
            Announcement announcement = announcementService.createStudentAnnouncement(announcementDTO, userId);
            logger.info("学生公告创建成功，ID: {}", announcement.getId());

            return ResponseEntity.ok(ResultVO.success(announcement));
        } catch (Exception e) {
            System.out.println("创建公告异常: " + e.getMessage());
            e.printStackTrace();
            logger.error("创建学生公告失败", e);
            Announcement errors = null;
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ResultVO.fail("创建公告失败: " + e.getMessage(), errors));
        }
    }

    // 学生查询自己的公告
    @GetMapping("/student/my")
    public ResponseEntity<ResultVO<List<Announcement>>> getMyAnnouncements() {
        logger.info("=== 学生查询自己的公告 ===");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        logger.info("Authentication: {}", authentication);

        try {
            Integer userId = getUserIdFromAuthentication(authentication);
            logger.info("用户ID: {}", userId);

            List<Announcement> announcements = announcementService.getStudentAnnouncements(userId);
            logger.info("查询到{}条公告", announcements.size());

            return ResponseEntity.ok(ResultVO.success(announcements));
        } catch (Exception e) {
            logger.error("查询公告失败: {}", e.getMessage(), e);
            throw e;
        }
    }

    // 学生更新自己的公告
    @PutMapping("/student/{id}")
    public ResponseEntity<ResultVO<Announcement>> updateStudentAnnouncement(
            @PathVariable Integer id,
            @Valid @RequestBody AnnouncementDTO announcementDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = getUserIdFromAuthentication(authentication);

        Announcement announcement = announcementService.updateStudentAnnouncement(id, announcementDTO, userId);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // 学生删除自己的公告
    @DeleteMapping("/student/{id}")
    public ResponseEntity<ResultVO<String>> deleteStudentAnnouncement(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = getUserIdFromAuthentication(authentication);

        announcementService.deleteStudentAnnouncement(id, userId);
        return ResponseEntity.ok(ResultVO.success("公告删除成功"));
    }

    // 学生提交公告审核
    @PostMapping("/student/{id}/submit")
    public ResponseEntity<ResultVO<Announcement>> submitAnnouncementForReview(@PathVariable Integer id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer userId = getUserIdFromAuthentication(authentication);

        Announcement announcement = announcementService.submitForReview(id, userId);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // 在AnnouncementController类中添加这个测试方法
    @PostMapping("/student/test")
    public ResponseEntity<ResultVO<String>> testStudentEndpoint() {
        logger.info("=== 测试学生端点被调用 ===");
        return ResponseEntity.ok(ResultVO.success("测试成功"));
    }

    // 在AnnouncementController类中添加这个最简单的测试方法
    @PostMapping("/student/simple-test")
    public ResponseEntity<String> simpleTest() {
        System.out.println("=== 简单测试端点被调用 ===");
        return ResponseEntity.ok("简单测试成功");
    }

    // ========== 管理员端接口 ==========

    // 管理员查询待审核的公告
    @GetMapping("/admin/pending")
    public ResponseEntity<ResultVO<List<Announcement>>> getPendingAnnouncements() {
        List<Announcement> announcements = announcementService.getPendingAnnouncements();
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    // 管理员查询已审核的公告
    @GetMapping("/admin/reviewed")
    public ResponseEntity<ResultVO<List<Announcement>>> getReviewedAnnouncements() {
        List<Announcement> announcements = announcementService.getReviewedAnnouncements();
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    // 管理员审核公告
    @PostMapping("/admin/{id}/review")
    public ResponseEntity<ResultVO<Announcement>> reviewAnnouncement(
            @PathVariable Integer id,
            @Valid @RequestBody AnnouncementReviewDTO reviewDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Integer reviewerId = getUserIdFromAuthentication(authentication);

        Announcement announcement = announcementService.reviewAnnouncement(id, reviewDTO, reviewerId);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // 管理员发布已通过的公告
    @PostMapping("/admin/{id}/publish")
    public ResponseEntity<ResultVO<Announcement>> publishAnnouncement(@PathVariable Integer id) {
        Announcement announcement = announcementService.publishAnnouncement(id);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // 管理员取消发布公告
    @PostMapping("/admin/{id}/unpublish")
    public ResponseEntity<ResultVO<Announcement>> unpublishAnnouncement(@PathVariable Integer id) {
        Announcement announcement = announcementService.unpublishAnnouncement(id);
        return ResponseEntity.ok(ResultVO.success(announcement));
    }

    // 管理员查看所有公告
    @GetMapping("/admin/all")
    public ResponseEntity<ResultVO<List<Announcement>>> getAllAnnouncements() {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        return ResponseEntity.ok(ResultVO.success(announcements));
    }

    // 管理员删除公告
    @DeleteMapping("/admin/{id}")
    public ResponseEntity<ResultVO<String>> deleteAnnouncementByAdmin(@PathVariable Integer id) {
        announcementService.deleteAnnouncement(id);
        return ResponseEntity.ok(ResultVO.success("公告删除成功"));
    }
}