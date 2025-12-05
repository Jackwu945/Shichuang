package src.main.java.com.cherrysigma.practise.service.impl;

import src.main.java.com.cherrysigma.practise.dto.AnnouncementDTO;
import src.main.java.com.cherrysigma.practise.entity.Announcement;
import src.main.java.com.cherrysigma.practise.entity.User;
import src.main.java.com.cherrysigma.practise.dao.AnnouncementMapper;
import src.main.java.com.cherrysigma.practise.dao.UserMapper;
import src.main.java.com.cherrysigma.practise.service.AnnouncementService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public List<AnnouncementDTO> getAllAnnouncementsDTO() {
        return announcementMapper.selectAllAnnouncements().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AnnouncementDTO getAnnouncementDTOById(Integer id) {
        Announcement announcement = announcementMapper.selectAnnouncementById(id);
        return announcement != null ? convertToDTO(announcement) : null;
    }

    @Override
    @Transactional
    public Integer createAnnouncement(AnnouncementDTO announcementDTO, String username) {
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("未找到用户");
        }

        Announcement announcement = new Announcement();
        BeanUtils.copyProperties(announcementDTO, announcement);
        announcement.setCreated_time(LocalDateTime.now());
        announcement.setUpdatedTime(LocalDateTime.now());
        announcement.setCreatorId(user.getId());
        announcement.setCreator_name(user.getUsername());

        announcementMapper.insertAnnouncement(announcement);
        return announcement.getId();
    }

    @Override
    @Transactional
    public boolean updateAnnouncement(AnnouncementDTO announcementDTO) {
        Announcement existingAnnouncement = announcementMapper.selectAnnouncementById(announcementDTO.getId());
        if (existingAnnouncement == null) {
            return false;
        }

        Announcement announcement = new Announcement();
        announcement.setId(announcementDTO.getId());
        announcement.setTitle(announcementDTO.getTitle());
        announcement.setContent(announcementDTO.getContent());
        announcement.setActive(announcementDTO.isActive());

        // Preserve these fields from the existing record
        announcement.setCreated_time(existingAnnouncement.getCreated_time());
        announcement.setCreatorId(existingAnnouncement.getCreatorId());
        announcement.setCreator_name(existingAnnouncement.getCreator_name());
        announcement.setUpdatedTime(LocalDateTime.now());

        return announcementMapper.updateAnnouncement(announcement) > 0;
    }

    @Override
    @Transactional
    public boolean deleteAnnouncement(Integer id) {
        return announcementMapper.deleteAnnouncementById(id) > 0;
    }

    private AnnouncementDTO convertToDTO(Announcement announcement) {
        AnnouncementDTO dto = new AnnouncementDTO();
        BeanUtils.copyProperties(announcement, dto);
        // 补偿历史脏数据：若创建时间或创建人缺失，使用更新时间或占位符
        if (dto.getCreated_time() == null) {
            dto.setCreated_time(announcement.getUpdatedTime());
        }
        if (dto.getCreator_name() == null) {
            dto.setCreator_name("系统");
        }
        return dto;
    }
}