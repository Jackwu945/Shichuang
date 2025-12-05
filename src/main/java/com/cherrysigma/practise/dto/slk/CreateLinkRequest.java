package src.main.java.com.cherrysigma.practise.dto.slk;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建短链接请求DTO
 */
@Data
public class CreateLinkRequest {
    private String longUrl;              // 原始长链接（必填）
    private String strategy;             // 生成策略：hash/random（可选，默认random）
    private String createdBy;            // 创建者（可选）
    private String description;          // 描述（可选）
    private LocalDateTime expireTime;    // 过期时间（可选）
    private String password;             // 访问密码（可选）
    private Integer ipLimit;             // IP限制次数（可选）
    private java.util.List<String> tags; // 标签列表（可选）
}
