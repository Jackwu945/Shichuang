package src.main.java.com.cherrysigma.practise.service;

import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class AiApiService {
    public String buildPrompt(String prompt, String difficulty) {
        return """
You are an experienced CHINESE problem designer for programming assignments.

Please generate a structured programming question in JSON format with the following fields:
- title
- description
- testCases (array of input/output)
- constraints

Requirements:
1. The question should match the specified difficulty level: %s.
2. It should have a real-life or humorous background when appropriate.
3. Test cases and constraints must be realistic and technically meaningful.
4. Output must be valid JSON and nothing else.
5. Output only valid JSON, do not wrap it with ```json or any markdown formatting.Do not include explanation, only output the JSON structure.
6. Use Chinese to generate the question and others except of testCases.
7. Return testCases as a **real JSON array**, not as a string.
8. Choose input/output formatting according to standard algorithm problem styles:
                  - Use line-based or tabular input for 2D arrays
                  - Use traditional competition-style inputs
Topic hint: %s
""".formatted(difficulty, prompt);
    }


    private static final String API_URL = "https://gpt-api.cc/v1/chat/completions";
    private static final String API_KEY = "sk-B5rvebzCmMouQzslkWWh0Lclt78Gm9J19z4WOABYDVhqoYtF";
    private static final String LANGUAGE = "Chinese";

    public String getGptResponse(String prompt, String difficulty) {
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("Authorization", API_KEY);

        String systemPrompt = buildPrompt(prompt,difficulty);


        Map<String, Object> message1 = new HashMap<>();
        message1.put("role", "system");
        message1.put("content", systemPrompt);

        Map<String, Object> message2 = new HashMap<>();
        message2.put("role", "user");
        message2.put("content", prompt);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-4o");
        body.put("messages", List.of(message1, message2));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(API_URL, request, Map.class);

        if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.getBody().get("choices");
            if (choices != null && !choices.isEmpty()) {
                Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
                return message != null ? (String) message.get("content") : "无响应内容";
            }
        }
        return null;
    }

//    // 测试方法，等效于Python的 main
//    public static void main(String[] args) throws Exception {
//        AiApiService client = new AiApiService();
//        String response = client.getGptResponse("请给出一个二分查找编程题");
//        System.out.println(response);
//    }
}