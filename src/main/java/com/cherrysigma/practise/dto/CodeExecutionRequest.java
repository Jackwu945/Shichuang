package com.cherrysigma.practise.dto;

import com.cherrysigma.practise.dto.deserializer.ProblemIdDeserializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CodeExecutionRequest {

    @NotBlank(message = "代码不能为空")
    private String code;

    @NotBlank(message = "编程语言不能为空")
    private String language;

    @JsonDeserialize(using = ProblemIdDeserializer.class)
    private Long problemId;
}