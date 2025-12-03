package com.cherrysigma.practise.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ProblemDTO {
    private Long id;
    private String title;
    private String description;
    private String difficulty;

    // 使用 Object 来接收任意类型（字符串或数组）
    @JsonProperty("examples")
    private Object examplesRaw;

    private String constraints;
    private Long courseId;
    private Long teacherId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 获取 examples 的字符串形式
    public String getExamples() {
        if (examplesRaw == null) {
            return null;
        }
        // 如果已经是字符串，直接返回
        if (examplesRaw instanceof String) {
            return (String) examplesRaw;
        }
        // 如果是其他类型（数组、对象等），转换为 JSON 字符串
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(examplesRaw);
        } catch (JsonProcessingException e) {
            return examplesRaw.toString();
        }
    }
}

