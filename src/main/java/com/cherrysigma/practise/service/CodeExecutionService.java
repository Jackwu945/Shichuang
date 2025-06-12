package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dto.CodeExecutionRequest;
import com.cherrysigma.practise.dto.CodeExecutionResponse;

public interface CodeExecutionService {

    CodeExecutionResponse executeCode(CodeExecutionRequest request);
}