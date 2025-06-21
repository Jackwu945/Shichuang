package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.BookDTO;
import com.cherrysigma.practise.service.BookService;
import com.cherrysigma.practise.service.FileStorageService;
import com.cherrysigma.practise.vo.ResultVO;
import com.github.pagehelper.PageInfo;
import org.mybatis.logging.Logger;
import org.mybatis.logging.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;
    
    @Autowired
    private FileStorageService fileStorageService;

    // BookController.java
@PostMapping("/add")
public ResponseEntity<ResultVO<Integer>> addBook(
    @RequestParam String title,
    @RequestParam String author,
    @RequestParam String isbn,
    @RequestParam(required = false) String publisher,
    @RequestParam Integer categoryId,
    @RequestParam(required = false) MultipartFile image) throws IOException {
    
    BookDTO bookDTO = new BookDTO();
    bookDTO.setTitle(title);
    bookDTO.setAuthor(author);
    bookDTO.setIsbn(isbn);
    bookDTO.setPublisher(publisher);
    bookDTO.setCategoryId(categoryId);
    
    if (image != null) {
        String imageUrl = fileStorageService.storeFile(image);
        bookDTO.setImageUrl(imageUrl);
    }
    
    int result = bookService.addBook(bookDTO);
    return ResponseEntity.ok(ResultVO.success(result));
}


@PostMapping(value = "/update", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public ResponseEntity<ResultVO<Integer>> updateBook(
    @RequestParam Integer id,
    @RequestParam String title,
    @RequestParam String author,
    @RequestParam String isbn,
    @RequestParam(required = false) String publisher,
    @RequestParam Integer categoryId,
    @RequestParam(value = "image", required = false) MultipartFile imageFile) {
    
    BookDTO bookDTO = new BookDTO();
    bookDTO.setId(id);
    bookDTO.setTitle(title);
    bookDTO.setAuthor(author);
    bookDTO.setIsbn(isbn);
    bookDTO.setPublisher(publisher);
    bookDTO.setCategoryId(categoryId);

    if (imageFile != null && !imageFile.isEmpty()) {
        String imageUrl = fileStorageService.storeFile(imageFile);
        bookDTO.setImageUrl(imageUrl);
    }

    int result = bookService.updateBook(bookDTO);
    return ResponseEntity.ok(ResultVO.success(result));
}


    @DeleteMapping
    public ResponseEntity<ResultVO<Integer>> deleteBook(@RequestParam Integer id) {
        int result = bookService.deleteBook(id);
        if (result > 0) {
            return ResponseEntity.ok(ResultVO.success(result));
        } else {
            return ResponseEntity.ok(ResultVO.fail("删除失败，图书不存在"));
        }
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<ResultVO<BookDTO>> getBookById(@PathVariable Integer id) {
        BookDTO book = bookService.getBookById(id);
        if (book != null) {
            return ResponseEntity.ok(ResultVO.success(book));
        } else {
            return ResponseEntity.ok(ResultVO.fail("图书不存在"));
        }
    }

    /**
     * 条件查询图书信息（支持分页）
     * @param title 图书名称（模糊查询，可选）
     * @param author 作者（模糊查询，可选）
     * @param categoryId 分类ID（精确查询，可选）
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @return 包含分页信息的响应实体
     */
    @GetMapping
    public ResponseEntity<ResultVO<PageInfo<BookDTO>>> queryBooks(
        @RequestParam(required = false) String title,
        @RequestParam(required = false) String author,
        @RequestParam(required = false) Integer categoryId,
        @RequestParam(defaultValue = "1") Integer pageNum,
        @RequestParam(defaultValue = "10") Integer pageSize) {
        PageInfo<BookDTO> pageInfo = bookService.queryBooks(title, author, categoryId, pageNum, pageSize);
        if (pageInfo.getList().isEmpty()) {
            return ResponseEntity.ok(ResultVO.fail("没有该书籍"));
        }
        return ResponseEntity.ok(ResultVO.success(pageInfo));
    }

    // 新增查询所有书籍接口
    @GetMapping("/all")
    public ResponseEntity<ResultVO<List<BookDTO>>> getAllBooks() {
        List<BookDTO> books = bookService.getAllBooks();
        return ResponseEntity.ok(ResultVO.success(books));
    }


}