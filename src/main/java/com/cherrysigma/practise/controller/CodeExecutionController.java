package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.entity.CodeExecution;
import src.main.java.com.cherrysigma.practise.vo.ApiResponse;
import src.main.java.com.cherrysigma.practise.dto.CodeExecutionRequest;
import src.main.java.com.cherrysigma.practise.dto.CodeExecutionResponse;
import src.main.java.com.cherrysigma.practise.service.CodeExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/code")
@CrossOrigin(origins = "*")
public class  CodeExecutionController {

    @Autowired
    private CodeExecutionService codeExecutionService;

    @PostMapping("/execute")
    public ApiResponse<CodeExecutionResponse> executeCode(@Validated @RequestBody CodeExecutionRequest request) {
        try {
            log.info("代码执行请求: 语言={}, 问题ID={}", request.getLanguage(), request.getProblemId());
            CodeExecutionResponse response = codeExecutionService.executeCode(request);
            return ApiResponse.success(response);
        } catch (Exception e) {
            log.error("代码执行失败", e);
            return ApiResponse.error("代码执行失败: " + e.getMessage());
        }
    }
    @GetMapping("/teacher/getSubmissions")
    public ApiResponse<List<CodeExecution>> getAllSubmissions() {
        try {
            log.info("获取所有代码提交记录");
            List<CodeExecution> submissions = codeExecutionService.getAllSubmissions();
            return ApiResponse.success(submissions);
        } catch (Exception e) {
            log.error("获取代码提交记录失败", e);
            return ApiResponse.error("获取代码提交记录失败: " + e.getMessage());
        }
    }
}