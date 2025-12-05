package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface BookMapper {
    /**
     * 插入新图书
     */
    int insert(Book book);

    /**
     * 更新图书信息
     */
    int update(Book book);

    /**
     * 根据ID删除图书
     */
    int delete(Integer id);

    /**
     * 根据ID查询图书
     */
    Book selectById(Integer id);



    
    List<Book> queryByConditions(@Param("title") String title, 
                           @Param("author") String author, 
                           @Param("categoryId") Integer categoryId);

    /**
     * 根据ISBN查询数量（用于检查唯一性）
     */
    int countByIsbn(String isbn);

    /**
     * 查询所有图书
     */
    List<Book> selectAllBooks();
}