package src.main.java.com.cherrysigma.practise.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TicketDTO {
    @Getter
    @Setter
    private Integer id; // 添加ID字段

    @NotNull(message = "学生ID不能为空")
    private Integer studentId;

    @NotNull(message = "课程编号不能为空")
    private Integer courseId;

    @NotBlank(message = "标题不能为空")
    @Size(max = 50, message = "标题长度不能超过50字")
    private String title;

    @NotBlank(message = "问题描述不能为空")
    @Size(min = 10, message = "问题描述至少需要10个字符")
    private String content;

    private List<String> attachments; // 附件数组

    private Integer status; // 工单状态

    private LocalDateTime createTime; // 创建时间

    private LocalDateTime updateTime; // 更新时间

    private LocalDateTime closedTime; // 关闭时间

    private Integer priority; // 优先级

    // 兼容性方法，用于处理controller中的userId使用
    public void setUserId(Integer userId) {
        this.studentId = userId;
    }

    public Integer getUserId() {
        return this.studentId;
    }

    public void setStudentName(String nameById) {
    }

    public void setCourseName(String nameById) {
    }
}