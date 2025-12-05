package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.BookCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface BookCategoryMapper {
    List<BookCategory> findAll();
    BookCategory findById(Integer id);
    void insert(BookCategory category);
    void update(BookCategory category);
    void deleteById(Integer id);
}