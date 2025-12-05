package src.main.java.com.cherrysigma.practise.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookCategory {
    private Integer id; //ID
    private String name; //类别名称
    private LocalDateTime createdAt;  //创建时间
    private LocalDateTime updatedAt;  //修改时间
}