package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dao.AnnouncementMapper;
import com.cherrysigma.practise.dao.UserMapper;
import com.cherrysigma.practise.dto.AnnouncementDTO;
import com.cherrysigma.practise.entity.Announcement;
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

    // All users can view announcements
    public List<Announcement> getAllActiveAnnouncements() {
        return announcementMapper.findAllActive();
    }

    public Announcement getAnnouncementById(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }
        return announcement;
    }

    // Only admin users can get all announcements (including inactive)
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public List<Announcement> getAllAnnouncements() {
        return announcementMapper.findAll();
    }

    // Only admin users can create announcements
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Announcement createAnnouncement(AnnouncementDTO announcementDTO, Integer creatorId) {
        User creator = userMapper.selectById(creatorId);
        if (creator == null) {
            throw new BusinessException("创建者不存在");
        }

        LocalDateTime now = LocalDateTime.now();

        Announcement announcement = new Announcement();
        announcement.setTitle(announcementDTO.getTitle());
        announcement.setContent(announcementDTO.getContent());
        announcement.setCreatorId(creatorId);
        announcement.setCreatorName(creator.getUsername());
        announcement.setCreatedTime(now);
        announcement.setUpdatedTime(now);
        announcement.setActive(announcementDTO.isActive());

        announcementMapper.insert(announcement);
        return announcement;
    }

    // Only admin users can update announcements
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public Announcement updateAnnouncement(Integer id, AnnouncementDTO announcementDTO) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcement.setTitle(announcementDTO.getTitle());
        announcement.setContent(announcementDTO.getContent());
        announcement.setActive(announcementDTO.isActive());
        announcement.setUpdatedTime(LocalDateTime.now());

        announcementMapper.update(announcement);
        return announcement;
    }

    // Only admin users can delete announcements
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public void deleteAnnouncement(Integer id) {
        Announcement announcement = announcementMapper.findById(id);
        if (announcement == null) {
            throw new BusinessException("公告不存在");
        }

        announcementMapper.delete(id);
    }
}