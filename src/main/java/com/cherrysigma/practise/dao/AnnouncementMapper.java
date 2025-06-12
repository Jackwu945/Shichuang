package com.cherrysigma.practise.dao;

    import com.cherrysigma.practise.entity.Announcement;
    import org.apache.ibatis.annotations.Mapper;
    import org.apache.ibatis.annotations.Param;

    import java.util.List;

    @Mapper
    public interface AnnouncementMapper {

        void insert(Announcement announcement);

        Announcement findById(Integer id);

        List<Announcement> findAllActive();

        List<Announcement> findAll();
        // 根据分类查询已发布的公告
        List<Announcement> findActiveByCategory(@Param("category") String category);

        // 查询学生自己的公告
        List<Announcement> findByCreatorId(@Param("creatorId") Integer creatorId);

        // 查询待审核的公告
        List<Announcement> findPendingAnnouncements();

        // 查询已审核的公告
        List<Announcement> findReviewedAnnouncements();

        void update(Announcement announcement);

        void delete(Integer id);
    }