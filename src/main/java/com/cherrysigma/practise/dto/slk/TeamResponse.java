package src.main.java.com.cherrysigma.practise.dto.slk;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class TeamResponse {
    private String id;
    private String name;
    private String ownerId;
    private List<String> members;
    private List<String> invites;
    private LocalDateTime createdAt;
}

