package src.main.java.com.cherrysigma.practise.dao;
    import src.main.java.com.cherrysigma.practise.entity.Announcement;
    import org.apache.ibatis.annotations.*;

    import java.util.List;

    @Mapper
    public interface AnnouncementMapper {

    @Select("SELECT id, title, content, active, " +
            "COALESCE(created_time, updated_time) AS created_time, " +
            "creator_id, COALESCE(creator_name, '系统') AS creator_name, " +
            "updated_time " +
            "FROM announcements ORDER BY created_time DESC")
        List<Announcement> selectAllAnnouncements();

    @Select("SELECT id, title, content, active, " +
            "COALESCE(created_time, updated_time) AS created_time, " +
            "creator_id, COALESCE(creator_name, '系统') AS creator_name, " +
            "updated_time " +
            "FROM announcements WHERE id = #{id}")
        Announcement selectAnnouncementById(@Param("id") Integer id);

        @Insert("INSERT INTO announcements (title, content, active, created_time, updated_time, creator_id, creator_name) " +
                "VALUES (#{title}, #{content}, #{active}, #{created_time}, #{updatedTime}, #{creatorId}, #{creator_name})")
        @Options(useGeneratedKeys = true, keyProperty = "id")
        int insertAnnouncement(Announcement announcement);

        @Update("UPDATE announcements SET title = #{title}, content = #{content}, active = #{active}, " +
                "updated_time = #{updatedTime} WHERE id = #{id}")
        int updateAnnouncement(Announcement announcement);

        @Delete("DELETE FROM announcements WHERE id = #{id}")
        int deleteAnnouncementById(@Param("id") Integer id);
    }