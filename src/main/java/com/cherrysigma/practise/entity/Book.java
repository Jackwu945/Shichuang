package src.main.java.com.cherrysigma.practise.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Book {
    private Integer id;
    private String title;
    private String author;
    private String isbn;
    private String publisher;
    private Integer categoryId; //类别id
    private LocalDateTime createdAt;
    private String imageUrl; // 新增封面图片URL字段
}