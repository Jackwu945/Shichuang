package src.main.java.com.cherrysigma.practise.service.executor;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

final class ExecutionUtils {
    private ExecutionUtils() {}

    static String readOutput(InputStream inputStream, int maxOutputSize) throws IOException {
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

    static String extractClassName(String code) {
        String[] lines = code.split("\n");
        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("public class ")) {
                String body = line.substring("public class ".length()).trim();
                int end = body.indexOf(' ');
                if (end == -1) {
                    end = body.indexOf('{');
                }
                return end == -1 ? body : body.substring(0, end).trim();
            }
        }
        return "Main";
    }
}

