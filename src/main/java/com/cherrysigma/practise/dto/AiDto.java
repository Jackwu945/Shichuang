package src.main.java.com.cherrysigma.practise.dto;

import jakarta.validation.constraints.NotBlank;

public class AiDto {

    @NotBlank(message = "提示词不能为空")
    private String prompt;

    @NotBlank(message = "难度不能为空")
    private String difficulty;

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}
