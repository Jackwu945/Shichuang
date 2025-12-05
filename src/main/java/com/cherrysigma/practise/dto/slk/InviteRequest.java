package src.main.java.com.cherrysigma.practise.dto.slk;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class InviteRequest {
    @NotBlank
    private String username; // 被邀请者的 username
}
