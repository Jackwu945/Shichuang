package com.cherrysigma.practise.dao;

    import com.cherrysigma.practise.entity.Announcement;
    import org.apache.ibatis.annotations.Mapper;

    import java.util.List;

    @Mapper
    public interface AnnouncementMapper {

        void insert(Announcement announcement);

        Announcement findById(Integer id);

        List<Announcement> findAllActive();

        List<Announcement> findAll();

        void update(Announcement announcement);

        void delete(Integer id);
    }