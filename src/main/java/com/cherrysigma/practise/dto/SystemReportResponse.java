package src.main.java.com.cherrysigma.practise.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SystemReportResponse {
    private Long reportId;
    private LocalDateTime serverReceiveTime;
    private String message;
}