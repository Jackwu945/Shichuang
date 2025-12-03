package com.cherrysigma.practise.service;

import com.cherrysigma.practise.dto.CodeExecutionRequest;
import com.cherrysigma.practise.dto.CodeExecutionResponse;
import com.cherrysigma.practise.entity.CodeExecution;
import com.cherrysigma.practise.dao.CodeExecutionMapper;
import com.cherrysigma.practise.service.CodeExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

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
            String result = null;
            switch (request.getLanguage().toLowerCase()) {
                case "python":
                    result = executePython(request.getCode());
                    break;
                case "java":
                    result = executeJava(request.getCode());
                    break;
                case "cpp":
                    result = executeCpp(request.getCode());
                    break;
                default:
                    throw new UnsupportedOperationException("不支持的编程语言: " + request.getLanguage());
            }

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

    private String executePython(String code) throws Exception {
        String fileName = "temp_" + System.currentTimeMillis() + ".py";
        Path filePath = Paths.get(tempDir, fileName);

        log.debug("创建Python文件: {}", filePath.toString());

        // 写入代码到文件
        Files.write(filePath, code.getBytes());

        try {
            ProcessBuilder pb = new ProcessBuilder("python3", filePath.toString());
            pb.directory(new File(tempDir));
            Process process = pb.start();

            // 等待执行完成或超时
            boolean finished = process.waitFor(timeout, TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("代码执行超时");
            }

            // 读取输出
            String output = readOutput(process.getInputStream());
            String error = readOutput(process.getErrorStream());

            if (process.exitValue() != 0) {
                throw new RuntimeException("执行错误: " + error);
            }

            return output;
        } finally {
            // 清理临时文件
            Files.deleteIfExists(filePath);
        }
    }

    private String executeJava(String code) throws Exception {
        String className = extractClassName(code);
        String fileName = className + ".java";
        Path filePath = Paths.get(tempDir, fileName);

        // 写入代码到文件
        Files.write(filePath, code.getBytes());

        try {
            // 编译
            ProcessBuilder compileBuilder = new ProcessBuilder("javac", fileName);
            compileBuilder.directory(new File(tempDir));
            Process compileProcess = compileBuilder.start();

            if (!compileProcess.waitFor(timeout, TimeUnit.MILLISECONDS)) {
                compileProcess.destroyForcibly();
                throw new RuntimeException("编译超时");
            }

            if (compileProcess.exitValue() != 0) {
                String error = readOutput(compileProcess.getErrorStream());
                throw new RuntimeException("编译错误: " + error);
            }

            // 运行
            ProcessBuilder runBuilder = new ProcessBuilder("java", className);
            runBuilder.directory(new File(tempDir));
            Process runProcess = runBuilder.start();

            if (!runProcess.waitFor(timeout, TimeUnit.MILLISECONDS)) {
                runProcess.destroyForcibly();
                throw new RuntimeException("代码执行超时");
            }

            String output = readOutput(runProcess.getInputStream());
            String error = readOutput(runProcess.getErrorStream());

            if (runProcess.exitValue() != 0) {
                throw new RuntimeException("执行错误: " + error);
            }

            return output;
        } finally {
            // 清理临时文件
            Files.deleteIfExists(filePath);
            Files.deleteIfExists(Paths.get(tempDir, className + ".class"));
        }
    }

    private String executeCpp(String code) throws Exception {
        String fileName = "temp_" + System.currentTimeMillis() + ".cpp";
        String execName = "temp_" + System.currentTimeMillis();
        Path filePath = Paths.get(tempDir, fileName);
        Path execPath = Paths.get(tempDir, execName);

        // 写入代码到文件
        Files.write(filePath, code.getBytes());

        try {
            // 编译
            ProcessBuilder compileBuilder = new ProcessBuilder("g++", "-o", execName, fileName);
            compileBuilder.directory(new File(tempDir));
            Process compileProcess = compileBuilder.start();

            if (!compileProcess.waitFor(timeout, TimeUnit.MILLISECONDS)) {
                compileProcess.destroyForcibly();
                throw new RuntimeException("编译超时");
            }

            if (compileProcess.exitValue() != 0) {
                String error = readOutput(compileProcess.getErrorStream());
                throw new RuntimeException("编译错误: " + error);
            }

            // 运行
            ProcessBuilder runBuilder = new ProcessBuilder("./" + execName);
            runBuilder.directory(new File(tempDir));
            Process runProcess = runBuilder.start();

            if (!runProcess.waitFor(timeout, TimeUnit.MILLISECONDS)) {
                runProcess.destroyForcibly();
                throw new RuntimeException("代码执行超时");
            }

            String output = readOutput(runProcess.getInputStream());
            String error = readOutput(runProcess.getErrorStream());

            if (runProcess.exitValue() != 0) {
                throw new RuntimeException("执行错误: " + error);
            }

            return output;
        } finally {
            // 清理临时文件
            Files.deleteIfExists(filePath);
            Files.deleteIfExists(execPath);
        }
    }

    private String extractClassName(String code) {
        // 简单的类名提取逻辑
        String[] lines = code.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("public class ")) {
                return line.substring(13, line.indexOf(' ', 13) == -1 ? line.indexOf('{') : line.indexOf(' ', 13))
                        .trim();
            }
        }
        return "Main";
    }

    private String readOutput(InputStream inputStream) throws IOException {
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
                if (output.length() > maxOutputSize) {
                    output.append("...\n输出过长，已截断");
                    break;
                }
            }
        }
        return output.toString();
    }
}