package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.CourseMaterial;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface CourseMaterialMapper {

    @Insert("INSERT INTO course_material(course_id, title, description, file_name, file_path, file_size, " +
           "file_type, upload_time, upload_user_id, download_count, is_visible, sort_order) " +
           "VALUES(#{courseId}, #{title}, #{description}, #{fileName}, #{filePath}, #{fileSize}, " +
           "#{fileType}, #{uploadTime}, #{uploadUserId}, #{downloadCount}, #{isVisible}, #{sortOrder})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(CourseMaterial material);

    @Select("SELECT * FROM course_material WHERE id = #{id}")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "title", column = "title"),
        @Result(property = "description", column = "description"),
        @Result(property = "fileName", column = "file_name"),
        @Result(property = "filePath", column = "file_path"),
        @Result(property = "fileSize", column = "file_size"),
        @Result(property = "fileType", column = "file_type"),
        @Result(property = "uploadTime", column = "upload_time"),
        @Result(property = "uploadUserId", column = "upload_user_id"),
        @Result(property = "downloadCount", column = "download_count"),
        @Result(property = "isVisible", column = "is_visible"),
        @Result(property = "sortOrder", column = "sort_order")
    })
    CourseMaterial findById(Long id);

    @Select("SELECT * FROM course_material WHERE course_id = #{courseId} AND is_visible = true ORDER BY sort_order ASC")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "title", column = "title"),
        @Result(property = "description", column = "description"),
        @Result(property = "fileName", column = "file_name"),
        @Result(property = "filePath", column = "file_path"),
        @Result(property = "fileSize", column = "file_size"),
        @Result(property = "fileType", column = "file_type"),
        @Result(property = "uploadTime", column = "upload_time"),
        @Result(property = "uploadUserId", column = "upload_user_id"),
        @Result(property = "downloadCount", column = "download_count"),
        @Result(property = "isVisible", column = "is_visible"),
        @Result(property = "sortOrder", column = "sort_order")
    })
    List<CourseMaterial> findVisibleByCourseId(Long courseId);

    @Select("SELECT * FROM course_material WHERE course_id = #{courseId} ORDER BY sort_order ASC")
    @Results({
        @Result(property = "id", column = "id"),
        @Result(property = "courseId", column = "course_id"),
        @Result(property = "title", column = "title"),
        @Result(property = "description", column = "description"),
        @Result(property = "fileName", column = "file_name"),
        @Result(property = "filePath", column = "file_path"),
        @Result(property = "fileSize", column = "file_size"),
        @Result(property = "fileType", column = "file_type"),
        @Result(property = "uploadTime", column = "upload_time"),
        @Result(property = "uploadUserId", column = "upload_user_id"),
        @Result(property = "downloadCount", column = "download_count"),
        @Result(property = "isVisible", column = "is_visible"),
        @Result(property = "sortOrder", column = "sort_order")
    })
    List<CourseMaterial> findAllByCourseId(Long courseId);
    // Add this method to CourseMaterialMapper.java
    @Select("SELECT m.*, c.course_name FROM course_material m " +
            "LEFT JOIN course c ON m.course_id = c.id " +
            "WHERE m.upload_user_id = #{uploaderId} " +
            "ORDER BY m.upload_time DESC")
    @Results({
            @Result(property = "id", column = "id"),
            @Result(property = "courseId", column = "course_id"),
            @Result(property = "title", column = "title"),
            @Result(property = "description", column = "description"),
            @Result(property = "fileName", column = "file_name"),
            @Result(property = "filePath", column = "file_path"),
            @Result(property = "fileSize", column = "file_size"),
            @Result(property = "fileType", column = "file_type"),
            @Result(property = "uploadTime", column = "upload_time"),
            @Result(property = "uploadUserId", column = "upload_user_id"),
            @Result(property = "downloadCount", column = "download_count"),
            @Result(property = "isVisible", column = "is_visible"),
            @Result(property = "sortOrder", column = "sort_order"),
            @Result(property = "course.courseName", column = "course_name")
    })
    List<CourseMaterial> findAllByUploaderId(Integer uploaderId);

    @Update("UPDATE course_material SET download_count = download_count + 1 WHERE id = #{id}")
    int incrementDownloadCount(Long id);

    @Update("UPDATE course_material SET title = #{title}, description = #{description}, " +
           "is_visible = #{isVisible}, sort_order = #{sortOrder} WHERE id = #{id}")
    int update(CourseMaterial material);

    @Delete("DELETE FROM course_material WHERE id = #{id}")
    int deleteById(Long id);

    @Delete("DELETE FROM course_material WHERE course_id = #{courseId}")
    int deleteByCourseId(Long courseId);

    @Update("UPDATE course_material SET file_name = #{fileName} WHERE id = #{id}")
    int updateFileName(@Param("id") Long id, @Param("fileName") String fileName);

}