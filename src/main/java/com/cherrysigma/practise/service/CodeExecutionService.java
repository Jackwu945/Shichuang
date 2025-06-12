package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dto.CodeExecutionRequest;
import com.cherrysigma.practise.dto.CodeExecutionResponse;
import com.cherrysigma.practise.entity.CodeExecution;
import java.util.List;

public interface CodeExecutionService {
    CodeExecutionResponse executeCode(CodeExecutionRequest request);
    List<CodeExecution> getAllSubmissions();
}