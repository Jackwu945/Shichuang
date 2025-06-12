package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dao.AnnouncementMapper;
import com.cherrysigma.practise.dao.UserMapper;
import com.cherrysigma.practise.dto.AnnouncementDTO;
import com.cherrysigma.practise.dto.AnnouncementReviewDTO;
import com.cherrysigma.practise.entity.Announcement;
import com.cherrysigma.practise.entity.AnnouncementCategory;
import com.cherrysigma.practise.entity.AnnouncementStatus;
import com.cherrysigma.practise.entity.User;
import com.cherrysigma.practise.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private UserMapper userMapper;

//    // All users can view announcements
//    public List<Announcement> getAllActiveAnnouncements() {
//        return announcementMapper.findAllActive();
//    }
//
//    public Announcement getAnnouncementById(Integer id) {
//        Announcement announcement = announcementMapper.findById(id);
//        if (announcement == null) {
//            throw new BusinessException("公告不存在");
//        }
//        return announcement;
//    }
//
//    // Only admin users can get all announcements (including inactive)
//    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
//    public List<Announcement> getAllAnnouncements() {
//        return announcementMapper.findAll();
//    }
//
//    // Only admin users can create announcements
//    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
//    public Announcement createAnnouncement(AnnouncementDTO announcementDTO, Integer creatorId) {
//        User creator = userMapper.selectById(creatorId);
//        if (creator == null) {
//            throw new BusinessException("创建者不存在");
//        }
//
//        LocalDateTime now = LocalDateTime.now();
//
//        Announcement announcement = new Announcement();
//        announcement.setTitle(announcementDTO.getTitle());
//        announcement.setContent(announcementDTO.getContent());
//        announcement.setCreatorId(creatorId);
//        announcement.setCreatorName(creator.getUsername());
//        announcement.setCreatedTime(now);
//        announcement.setUpdatedTime(now);
//        announcement.setActive(announcementDTO.isActive());
//
//        announcementMapper.insert(announcement);
//        return announcement;
//    }
//
//    // Only admin users can update announcements
//    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
//    public Announcement updateAnnouncement(Integer id, AnnouncementDTO announcementDTO) {
//        Announcement announcement = announcementMapper.findById(id);
//        if (announcement == null) {
//            throw new BusinessException("公告不存在");
//        }
//
//        announcement.setTitle(announcementDTO.getTitle());
//        announcement.setContent(announcementDTO.getContent());
//        announcement.setActive(announcementDTO.isActive());
//        announcement.setUpdatedTime(LocalDateTime.now());
//
//        announcementMapper.update(announcement);
//        return announcement;
//    }
//
//    // Only admin users can delete announcements
//    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
//    public void deleteAnnouncement(Integer id) {
//        Announcement announcement = announcementMapper.findById(id);
//        if (announcement == null) {
//            throw new BusinessException("公告不存在");
//        }
//
//        announcementMapper.delete(id);
//    }
// 所有用户可以查看已发布的公告
public List<Announcement> getAllActiveAnnouncements() {
    return announcementMapper.findAllActive();
}

    // 根据分类查询已发布的公告
    public List<Announcement> getActiveAnnouncementsByCategory(String category) {
        // 验证分类是否有效
        try {
            AnnouncementCategory.fromCode(category);
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的公告分类");
        }
        return announcementMapper.findActiveByCategory(category);
    }

    public Announcement getAnnouncementById(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        return announcement;
    }

    // ========== 学生端功能 ==========

    // 学生创建公告（草稿状态）
    public Announcement createStudentAnnouncement(AnnouncementDTO announcementDTO, Integer creatorId) {
        User creator = userMapper.selectById(creatorId);
        if (creator == null) {
            throw new BusinessException("创建者不存在");
        }

        // 验证分类
        try {
            AnnouncementCategory.fromCode(announcementDTO.getCategory());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的公告分类");
        }

        LocalDateTime now = LocalDateTime.now();

        Announcement announcement = new Announcement();
        announcement.setTitle(announcementDTO.getTitle());
        announcement.setContent(announcementDTO.getContent());
        announcement.setCategory(announcementDTO.getCategory());
        announcement.setStatus(AnnouncementStatus.DRAFT.getCode()); // 默认为草稿状态
        announcement.setCreatorId(creatorId);
        announcement.setCreatorName(creator.getUsername());
        announcement.setCreatedTime(now);
        announcement.setUpdatedTime(now);
        announcement.setActive(false); // 默认不激活

        announcementMapper.insert(announcement);
        return announcement;
    }

    // 学生查询自己的公告
    public List<Announcement> getStudentAnnouncements(Integer creatorId) {
        return announcementMapper.findByCreatorId(creatorId);
    }

    // 学生更新自己的公告（仅限草稿和被拒绝状态）
    public Announcement updateStudentAnnouncement(Integer id, AnnouncementDTO announcementDTO, Integer userId) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        // 检查权限
        if (!announcement.getCreatorId().equals(userId)) {
            throw new BusinessException("无权限修改此公告");
        }

        // 检查状态
        AnnouncementStatus status = announcement.getStatusEnum();
        if (status != AnnouncementStatus.DRAFT && status != AnnouncementStatus.REJECTED) {
            throw new BusinessException("只能修改草稿或被拒绝的公告");
        }

        // 验证分类
        try {
            AnnouncementCategory.fromCode(announcementDTO.getCategory());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的公告分类");
        }

        announcement.setTitle(announcementDTO.getTitle());
        announcement.setContent(announcementDTO.getContent());
        announcement.setCategory(announcementDTO.getCategory());
        announcement.setUpdatedTime(LocalDateTime.now());

        // 如果是被拒绝的公告重新编辑，重置为草稿状态
        if (status == AnnouncementStatus.REJECTED) {
            announcement.setStatus(AnnouncementStatus.DRAFT.getCode());
            announcement.setReviewerId(null);
            announcement.setReviewerName(null);
            announcement.setReviewTime(null);
            announcement.setReviewComment(null);
        }

        announcementMapper.update(announcement);
        return announcement;
    }

    // 学生删除自己的公告（仅限草稿和被拒绝状态）
    public void deleteStudentAnnouncement(Integer id, Integer userId) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        // 检查权限
        if (!announcement.getCreatorId().equals(userId)) {
            throw new BusinessException("无权限删除此公告");
        }

        // 检查状态
        AnnouncementStatus status = announcement.getStatusEnum();
        if (status != AnnouncementStatus.DRAFT && status != AnnouncementStatus.REJECTED) {
            throw new BusinessException("只能删除草稿或被拒绝的公告");
        }

        announcementMapper.delete(id);
    }

    // 学生提交公告审核
    public Announcement submitForReview(Integer id, Integer userId) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        // 检查权限
        if (!announcement.getCreatorId().equals(userId)) {
            throw new BusinessException("无权限操作此公告");
        }

        // 检查状态
        if (announcement.getStatusEnum() != AnnouncementStatus.DRAFT) {
            throw new BusinessException("只能提交草稿状态的公告");
        }

        announcement.setStatus(AnnouncementStatus.PENDING.getCode());
        announcement.setUpdatedTime(LocalDateTime.now());

        announcementMapper.update(announcement);
        return announcement;
    }

    // ========== 管理员端功能 ==========

    // 管理员查询待审核的公告
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<Announcement> getPendingAnnouncements() {
        return announcementMapper.findPendingAnnouncements();
    }

    // 管理员查询已审核的公告
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<Announcement> getReviewedAnnouncements() {
        return announcementMapper.findReviewedAnnouncements();
    }

    // 管理员审核公告
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Announcement reviewAnnouncement(Integer id, AnnouncementReviewDTO reviewDTO, Integer reviewerId) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        // 检查状态
        if (announcement.getStatusEnum() != AnnouncementStatus.PENDING) {
            throw new BusinessException("只能审核待审核状态的公告");
        }

        User reviewer = userMapper.selectById(reviewerId);
        if (reviewer == null) {
            throw new BusinessException("审核者不存在");
        }

        LocalDateTime now = LocalDateTime.now();

        // 设置审核信息
        announcement.setReviewerId(reviewerId);
        announcement.setReviewerName(reviewer.getUsername());
        announcement.setReviewTime(now);
        announcement.setReviewComment(reviewDTO.getReviewComment());
        announcement.setUpdatedTime(now);

        if (reviewDTO.getApproved()) {
            // 审核通过
            announcement.setStatus(AnnouncementStatus.APPROVED.getCode());
            // 如果选择立即发布，则激活公告
            if (reviewDTO.getPublishImmediately()) {
                announcement.setActive(true);
            }
        } else {
            // 审核拒绝
            announcement.setStatus(AnnouncementStatus.REJECTED.getCode());
            announcement.setActive(false);
        }

        announcementMapper.update(announcement);
        return announcement;
    }

    // 管理员发布已通过的公告
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Announcement publishAnnouncement(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        if (announcement.getStatusEnum() != AnnouncementStatus.APPROVED) {
            throw new BusinessException("只能发布已通过审核的公告");
        }

        announcement.setActive(true);
        announcement.setUpdatedTime(LocalDateTime.now());

        announcementMapper.update(announcement);
        return announcement;
    }

    // 管理员取消发布公告
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Announcement unpublishAnnouncement(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcement.setActive(false);
        announcement.setUpdatedTime(LocalDateTime.now());

        announcementMapper.update(announcement);
        return announcement;
    }

    // 管理员查看所有公告（包括未激活的）
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<Announcement> getAllAnnouncements() {
        return announcementMapper.findAll();
    }

    // 管理员删除公告
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void deleteAnnouncement(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcementMapper.delete(id);
    }
}