package com.cherrysigma.practise.controller;

import com.cherrysigma.practise.dto.BookDTO;
import com.cherrysigma.practise.service.BookService;
import com.cherrysigma.practise.vo.ResultVO;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/books")
public class BookController {

    @Autowired
    private BookService bookService;

    @PostMapping("/add")
    public ResponseEntity<ResultVO<Integer>> addBook(@RequestBody @Validated BookDTO bookDTO) {
        // 检查ISBN是否已存在
        if (bookService.isIsbnExists(bookDTO.getIsbn())) {
            return ResponseEntity.ok(ResultVO.fail("ISBN已存在，请检查输入", errors));
        }
        int result = bookService.addBook(bookDTO);
        return ResponseEntity.ok(ResultVO.success(result));
    }

    @PostMapping("/update")
    public ResponseEntity<ResultVO<Integer>> updateBook(@RequestBody BookDTO bookDTO) {
        if (bookDTO.getId() == null) {
            return ResponseEntity.ok(ResultVO.fail("ID不能为空", errors));
        }
        int result = bookService.updateBook(bookDTO);
        if (result > 0) {
            return ResponseEntity.ok(ResultVO.success(result));
        } else {
            return ResponseEntity.ok(ResultVO.fail("更新失败，图书不存在", errors));
        }
    }

    @DeleteMapping
    public ResponseEntity<ResultVO<Integer>> deleteBook(@RequestParam Integer id) {
        int result = bookService.deleteBook(id);
        if (result > 0) {
            return ResponseEntity.ok(ResultVO.success(result));
        } else {
            return ResponseEntity.ok(ResultVO.fail("删除失败，图书不存在", errors));
        }
    }

    @GetMapping("/detail/{id}")
    public ResponseEntity<ResultVO<BookDTO>> getBookById(@PathVariable Integer id) {
        BookDTO book = bookService.getBookById(id);
        if (book != null) {
            return ResponseEntity.ok(ResultVO.success(book));
        } else {
            return ResponseEntity.ok(ResultVO.fail("图书不存在", errors));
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
            return ResponseEntity.ok(ResultVO.fail("没有该书籍", errors));
        }
        return ResponseEntity.ok(ResultVO.success(pageInfo));
    }
}