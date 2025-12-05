package src.main.java.com.cherrysigma.practise.service.executor;

import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Component
public class PythonExecutor implements LanguageExecutor {
    @Override
    public boolean supports(String language) {
        return "python".equalsIgnoreCase(language) || "py".equalsIgnoreCase(language);
    }

    @Override
    public String execute(String code, long timeout, String tempDir, int maxOutputSize) throws Exception {
        String fileName = "temp_" + System.currentTimeMillis() + ".py";
        Path filePath = Paths.get(tempDir, fileName);
        Files.write(filePath, code.getBytes());
        try {
            ProcessBuilder pb = new ProcessBuilder("python3", filePath.toString());
            pb.directory(new File(tempDir));
            Process process = pb.start();

            boolean finished = process.waitFor(timeout, TimeUnit.MILLISECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("代码执行超时");
            }

            String output = ExecutionUtils.readOutput(process.getInputStream(), maxOutputSize);
            String error = ExecutionUtils.readOutput(process.getErrorStream(), maxOutputSize);
            if (process.exitValue() != 0) {
                throw new RuntimeException("执行错误: " + error);
            }
            return output;
        } finally {
            Files.deleteIfExists(filePath);
        }
    }
}

