package src.main.java.com.cherrysigma.practise.service.executor;

import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Component
public class JavaExecutor implements LanguageExecutor {
    @Override
    public boolean supports(String language) {
        return "java".equalsIgnoreCase(language);
    }

    @Override
    public String execute(String code, long timeout, String tempDir, int maxOutputSize) throws Exception {
        String className = ExecutionUtils.extractClassName(code);
        String fileName = className + ".java";
        Path filePath = Paths.get(tempDir, fileName);
        Files.write(filePath, code.getBytes());
        try {
            ProcessBuilder compileBuilder = new ProcessBuilder("javac", fileName);
            compileBuilder.directory(new File(tempDir));
            Process compileProcess = compileBuilder.start();
            if (!compileProcess.waitFor(timeout, TimeUnit.MILLISECONDS)) {
                compileProcess.destroyForcibly();
                throw new RuntimeException("编译超时");
            }
            if (compileProcess.exitValue() != 0) {
                String error = ExecutionUtils.readOutput(compileProcess.getErrorStream(), maxOutputSize);
                throw new RuntimeException("编译错误: " + error);
            }

            ProcessBuilder runBuilder = new ProcessBuilder("java", className);
            runBuilder.directory(new File(tempDir));
            Process runProcess = runBuilder.start();
            if (!runProcess.waitFor(timeout, TimeUnit.MILLISECONDS)) {
                runProcess.destroyForcibly();
                throw new RuntimeException("代码执行超时");
            }

            String output = ExecutionUtils.readOutput(runProcess.getInputStream(), maxOutputSize);
            String error = ExecutionUtils.readOutput(runProcess.getErrorStream(), maxOutputSize);
            if (runProcess.exitValue() != 0) {
                throw new RuntimeException("执行错误: " + error);
            }
            return output;
        } finally {
            Files.deleteIfExists(filePath);
            Files.deleteIfExists(Paths.get(tempDir, className + ".class"));
        }
    }
}

