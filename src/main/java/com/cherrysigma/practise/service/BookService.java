package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dto.BookDTO;
import com.cherrysigma.practise.entity.Book;
import com.cherrysigma.practise.dao.BookMapper;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookService {

    @Autowired
    private BookMapper bookMapper;

    /**
     * 添加新图书
     */
    public int addBook(BookDTO bookDTO) {
        Book book = new Book();
        BeanUtils.copyProperties(bookDTO, book);
        return bookMapper.insert(book);
    }

    /**
     * 更新图书信息
     */
    public int updateBook(BookDTO bookDTO) {
        Book book = new Book();
        BeanUtils.copyProperties(bookDTO, book);
        return bookMapper.update(book);
    }

    /**
     * 根据ID删除图书
     */
    public int deleteBook(Integer id) {
        return bookMapper.delete(id);
    }

    /**
     * 根据ID查询图书
     */
    public BookDTO getBookById(Integer id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            return null;
        }

        BookDTO bookDTO = new BookDTO();
        BeanUtils.copyProperties(book, bookDTO);
        return bookDTO;
    }

    /**
     * 获取所有图书
     */
    public List<BookDTO> getAllBooks() {
        List<Book> books = bookMapper.selectAll();
        return books.stream()
                .map(book -> {
                    BookDTO dto = new BookDTO();
                    BeanUtils.copyProperties(book, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据分类查询图书
     */
    public List<BookDTO> getBooksByCategory(Integer categoryId) {
        List<Book> books = bookMapper.selectByCategory(categoryId);
        return books.stream()
                .map(book -> {
                    BookDTO dto = new BookDTO();
                    BeanUtils.copyProperties(book, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 根据书名或作者搜索图书
     */
    public List<BookDTO> searchBooks(String keyword) {
        List<Book> books = bookMapper.search(keyword);
        return books.stream()
                .map(book -> {
                    BookDTO dto = new BookDTO();
                    BeanUtils.copyProperties(book, dto);
                    return dto;
                })
                .collect(Collectors.toList());
    }

    /**
     * 检查ISBN是否存在
     */
    public boolean isIsbnExists(String isbn) {
        return bookMapper.countByIsbn(isbn) > 0;
    }
}