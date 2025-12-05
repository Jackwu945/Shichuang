package src.main.java.com.cherrysigma.practise.service.impl;

import src.main.java.com.cherrysigma.practise.entity.BookCategory;
import src.main.java.com.cherrysigma.practise.dao.BookCategoryMapper;
import src.main.java.com.cherrysigma.practise.service.BookCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookCategoryServiceImpl implements BookCategoryService {
    @Autowired
    private BookCategoryMapper bookCategoryMapper;

    @Override
    public List<BookCategory> getAllCategories() {
        return bookCategoryMapper.findAll();
    }

    @Override
    public BookCategory getCategoryById(Integer id) {
        return bookCategoryMapper.findById(id);
    }

    @Override
    public BookCategory createCategory(BookCategory category) {
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        bookCategoryMapper.insert(category);
        return category;
    }

    @Override
    public BookCategory updateCategory(Integer id, BookCategory category) {
        category.setId(id);
        category.setUpdatedAt(LocalDateTime.now());
        bookCategoryMapper.update(category);
        return category;
    }

    @Override
    public void deleteCategory(Integer id) {
        bookCategoryMapper.deleteById(id);
    }
}