package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dto.BookDTO;
import com.cherrysigma.practise.entity.Book;
import com.cherrysigma.practise.dao.BookMapper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

import com.github.pagehelper.PageHelper;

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
        // 先获取现有图书信息
        Book existingBook = bookMapper.selectById(bookDTO.getId());
        if (existingBook == null) {
            return 0;
        }
        
        // 只更新非空字段
        if (bookDTO.getTitle() != null) {
            existingBook.setTitle(bookDTO.getTitle());
        }
        if (bookDTO.getAuthor() != null) {
            existingBook.setAuthor(bookDTO.getAuthor());
        }
        if (bookDTO.getIsbn() != null) {
            existingBook.setIsbn(bookDTO.getIsbn());
        }
        if (bookDTO.getPublisher() != null) {
            existingBook.setPublisher(bookDTO.getPublisher());
        }
        if (bookDTO.getCategoryId() != null) {
            existingBook.setCategoryId(bookDTO.getCategoryId());
        }
        
        return bookMapper.update(existingBook);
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
     * 检查ISBN是否存在
     */
    public boolean isIsbnExists(String isbn) {
        return bookMapper.countByIsbn(isbn) > 0;
    }

    public PageInfo<BookDTO> queryBooks(String title, String author, Integer categoryId, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Book> books = bookMapper.queryByConditions(title, author, categoryId);
        List<BookDTO> bookDTOs = books.stream()
            .map(book -> {
                BookDTO dto = new BookDTO();
                BeanUtils.copyProperties(book, dto);
                return dto;
            })
            .collect(Collectors.toList());
        return new PageInfo<>(bookDTOs);
    }
}