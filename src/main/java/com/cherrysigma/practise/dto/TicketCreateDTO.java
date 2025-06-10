package com.cherrysigma.practise.dto;

// TicketCreateDTO.java
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class TicketCreateDTO {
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

    private List<String> attachments; // 新增附件数组
}
