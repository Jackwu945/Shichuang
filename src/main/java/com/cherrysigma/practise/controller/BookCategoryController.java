package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.entity.BookCategory;
import src.main.java.com.cherrysigma.practise.service.BookCategoryService;
import src.main.java.com.cherrysigma.practise.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 书籍类别控制器
 * 提供书籍类别的增删改查API接口
 * 访问路径前缀：/category
 */
@Slf4j
@RestController
@RequestMapping("/api/category")
public class BookCategoryController {
    @Autowired
    private BookCategoryService bookCategoryService;

    @GetMapping
    public ResponseEntity<ResultVO<List<BookCategory>>> getAllCategories() {
        List<BookCategory> categories = bookCategoryService.getAllCategories();
        return ResponseEntity.ok(ResultVO.success(categories));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ResultVO<BookCategory>> getCategoryById(@PathVariable Integer id) {
        BookCategory category = bookCategoryService.getCategoryById(id);
        if (category != null) {
            return ResponseEntity.ok(ResultVO.success(category));
        } else {
            return ResponseEntity.ok(ResultVO.fail("未找到ID为" + id + "的类别")); // 提供明确的错误信息
        }
    }

    @PostMapping
    public ResponseEntity<ResultVO<BookCategory>> createCategory(@RequestBody BookCategory category) {
        BookCategory created = bookCategoryService.createCategory(category);
        return ResponseEntity.ok(ResultVO.success(created));
    }

    @PutMapping
    public ResponseEntity<ResultVO<BookCategory>> updateCategory(@RequestBody BookCategory category) {
        if(category.getId() == null) {
            return ResponseEntity.badRequest().body(ResultVO.fail("ID不能为空"));
        }
        BookCategory updated = bookCategoryService.updateCategory(category.getId(), category);
        if(updated != null) {
            return ResponseEntity.ok(ResultVO.success(updated));
        } else {
            return ResponseEntity.ok(ResultVO.fail("更新失败"));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ResultVO<Void>> deleteCategory(@PathVariable Integer id) {
        bookCategoryService.deleteCategory(id);
        return ResponseEntity.ok(ResultVO.success(null));
    }
}
