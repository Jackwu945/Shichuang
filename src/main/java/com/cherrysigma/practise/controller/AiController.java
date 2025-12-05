package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.dto.AiDto;
import src.main.java.com.cherrysigma.practise.service.AiApiService;
import src.main.java.com.cherrysigma.practise.vo.ResultVO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    @Autowired
    private AiApiService aiService;

    /**
     * 老师输入提示词，让 AI 生成结构化题目数据（JSON）
     */
    @PostMapping("/generate-question")
    public ResponseEntity<ResultVO<String>> generateQuestion(@Valid @RequestBody AiDto promptDTO) {
        String aiJsonResponse = aiService.getGptResponse(promptDTO.getPrompt(),promptDTO.getDifficulty());
        return ResponseEntity.ok(ResultVO.success(aiJsonResponse));
    }
}
