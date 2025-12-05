package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.FileMaterial;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

@Repository
public interface MaterialDAO {
    /**
     * Get material by id
     * @param id material id
     * @return material entity
     */
    @Select("SELECT id, file_name as originalName, file_path as filePath, " +
           "file_type as contentType, course_id as courseId, file_size as size " +
           "FROM course_material WHERE id = #{id}")
    FileMaterial getMaterialById(Long id);
}