package src.main.java.com.cherrysigma.practise.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {

    private Integer id; //工单id

    private Integer studentId; // 新增学生ID

    private Integer courseId;  // 新增课程ID

    private String title; // 新增标题

    private String content; // 新增内容

    private String attachments; // 新增附件

    private Integer status; // 新增状态字段 0: 未解决 1: 已解决 2: 无法解决 3: 已关闭

    private LocalDateTime createTime; // 新增创建时间字段

    private LocalDateTime updateTime; // 新增更新时间字段
    
    private LocalDateTime closedTime; // 新增关闭时间字段

    private Integer priority; // 新增优先级字段 0: 普通 1: 重要 2: 紧急

    private String studentName; // 新增学生姓名

    private String courseName; // 新增课程名称

}
