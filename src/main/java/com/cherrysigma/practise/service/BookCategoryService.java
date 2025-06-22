package com.cherrysigma.practise.service;

import com.cherrysigma.practise.entity.BookCategory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface BookCategoryService {
    List<BookCategory> getAllCategories();
    BookCategory getCategoryById(Integer id);
    BookCategory createCategory(BookCategory category);
    BookCategory updateCategory(Integer id, BookCategory category);
    void deleteCategory(Integer id);
}