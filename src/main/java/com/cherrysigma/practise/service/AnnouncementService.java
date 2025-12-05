package src.main.java.com.cherrysigma.practise.service;

    import src.main.java.com.cherrysigma.practise.dto.AnnouncementDTO;

    import java.util.List;

    public interface AnnouncementService {
        List<AnnouncementDTO> getAllAnnouncementsDTO();

        AnnouncementDTO getAnnouncementDTOById(Integer id);

        Integer createAnnouncement(AnnouncementDTO announcementDTO, String username);

        boolean updateAnnouncement(AnnouncementDTO announcementDTO);

        boolean deleteAnnouncement(Integer id);
    }