package src.main.java.com.cherrysigma.practise.dto.slk;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 更新短链接请求DTO
 */
@Data
public class UpdateLinkRequest {
    private String description;          // 新描述（可选）
    private LocalDateTime expireTime;    // 新过期时间（可选）
    private String password;             // 新密码（可选）
    private Integer ipLimit;             // 新IP限制（可选）
    private java.util.List<String> tags; // 新标签列表（可选）
}
