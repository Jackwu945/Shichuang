package src.main.java.com.cherrysigma.practise.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class CodeExecutionRequest {

    @NotBlank(message = "代码不能为空")
    private String code;

    @NotBlank(message = "编程语言不能为空")
    private String language;

    private Long problemId;
}