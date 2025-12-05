package src.main.java.com.cherrysigma.practise.service;

import src.main.java.com.cherrysigma.practise.dto.CodeExecutionRequest;
import src.main.java.com.cherrysigma.practise.dto.CodeExecutionResponse;
import src.main.java.com.cherrysigma.practise.entity.CodeExecution;
import src.main.java.com.cherrysigma.practise.dao.CodeExecutionMapper;
import src.main.java.com.cherrysigma.practise.service.executor.LanguageExecutor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class CodeExecutionServiceImpl implements CodeExecutionService {

    @Autowired
    private CodeExecutionMapper codeExecutionMapper;

    @Value("${code-execution.timeout:10000}")
    private long timeout;

    @Value("${code-execution.temp-dir:./temp}")
    private String tempDirConfig;

    private String tempDir; // 实际使用的绝对路径

    @Value("${code-execution.max-output-size:10240}")
    private int maxOutputSize;

    @Autowired
    private List<LanguageExecutor> executors;

    @PostConstruct
    public void init() {
        try {
            // 将配置的临时目录转换为绝对路径
            Path tempPath = Paths.get(tempDirConfig).toAbsolutePath().normalize();
            tempDir = tempPath.toString();

            // 确保临时目录存在
            if (!Files.exists(tempPath)) {
                Files.createDirectories(tempPath);
            }

            log.info("临时文件目录初始化完成: {}", tempDir);
        } catch (Exception e) {
            log.error("临时文件目录初始化失败", e);
            throw new RuntimeException("临时文件目录初始化失败", e);
        }
    }
    @Override
    public List<CodeExecution> getAllSubmissions() {
        log.info("获取所有代码提交记录");
        return codeExecutionMapper.selectAllSubmissions();
    }
    @Override
    public CodeExecutionResponse executeCode(CodeExecutionRequest request) {
        long startTime = System.currentTimeMillis();
        CodeExecutionResponse response = new CodeExecutionResponse();

        // 保存执行记录
        CodeExecution execution = new CodeExecution();
        execution.setProblemId(request.getProblemId());
        execution.setLanguage(request.getLanguage());
        execution.setCode(request.getCode());
        execution.setCreateTime(LocalDateTime.now());

        try {
            LanguageExecutor executor = selectExecutor(request.getLanguage());
            String result = executor.execute(request.getCode(), timeout, tempDir, maxOutputSize);

            long executionTime = System.currentTimeMillis() - startTime;

            response.setStatus("success");
            response.setOutput(result);
            response.setExecutionTime(executionTime);

            execution.setStatus("success");
            execution.setOutput(result);
            execution.setExecutionTime(executionTime);

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;

            log.error("代码执行失败", e);
            response.setStatus("error");
            response.setError(e.getMessage());
            response.setOutput("");
            response.setExecutionTime(executionTime);

            execution.setStatus("error");
            execution.setError(e.getMessage());
            execution.setExecutionTime(executionTime);
        }

        // 保存执行记录到数据库
        codeExecutionMapper.insert(execution);

        return response;
    }

    private LanguageExecutor selectExecutor(String language) {
        Optional<LanguageExecutor> executor = executors.stream()
                .filter(e -> e.supports(language))
                .findFirst();
        return executor.orElseThrow(() -> new UnsupportedOperationException("不支持的编程语言: " + language));
    }
}