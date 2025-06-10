package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.BookDTO;
import com.cherrysigma.practise.service.BookService;
import com.cherrysigma.practise.vo.ResultVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @PostMapping("/add")
    public ResponseEntity<ResultVO<Integer>> addBook(@RequestBody @Validated BookDTO bookDTO) {
        // 检查ISBN是否已存在
        if (bookService.isIsbnExists(bookDTO.getIsbn())) {
            return ResponseEntity.ok(ResultVO.fail("ISBN已存在，请检查输入"));
        }
        int result = bookService.addBook(bookDTO);
        return ResponseEntity.ok(ResultVO.success(result));
    }

    @PostMapping("/update")
    public ResponseEntity<ResultVO<Integer>> updateBook(@RequestBody @Validated BookDTO bookDTO) {
        int result = bookService.updateBook(bookDTO);
        if (result > 0) {
            return ResponseEntity.ok(ResultVO.success(result));
        } else {
            return ResponseEntity.ok(ResultVO.fail("更新失败，图书不存在"));
        }
    }

    @PostMapping("/delete")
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

    @GetMapping("/all")
    public ResponseEntity<ResultVO<List<BookDTO>>> getAllBooks() {
        List<BookDTO> books = bookService.getAllBooks();
        return ResponseEntity.ok(ResultVO.success(books));
    }

    @GetMapping("/list")
    public ResponseEntity<ResultVO<List<BookDTO>>> getBooksByCategory(@RequestParam Integer categoryId) {
        List<BookDTO> books = bookService.getBooksByCategory(categoryId);
        return ResponseEntity.ok(ResultVO.success(books));
    }

    @GetMapping("/search")
    public ResponseEntity<ResultVO<List<BookDTO>>> searchBooks(@RequestParam String keyword) {
        List<BookDTO> books = bookService.searchBooks(keyword);
        return ResponseEntity.ok(ResultVO.success(books));
    }

    @GetMapping("/count")
    public ResponseEntity<ResultVO<Integer>> getBookCount() {
        List<BookDTO> books = bookService.getAllBooks();
        return ResponseEntity.ok(ResultVO.success(books.size()));
    }
}