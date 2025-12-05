package src.main.java.com.cherrysigma.practise.dto.slk;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateTeamRequest {
    @NotBlank
    private String name;
}
