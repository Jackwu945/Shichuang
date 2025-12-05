package src.main.java.com.cherrysigma.practise.service;

import src.main.java.com.cherrysigma.practise.dto.CodeExecutionRequest;
import src.main.java.com.cherrysigma.practise.dto.CodeExecutionResponse;
import src.main.java.com.cherrysigma.practise.entity.CodeExecution;
import java.util.List;

public interface CodeExecutionService {
    CodeExecutionResponse executeCode(CodeExecutionRequest request);
    List<CodeExecution> getAllSubmissions();
}