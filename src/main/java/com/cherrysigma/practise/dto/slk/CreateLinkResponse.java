package src.main.java.com.cherrysigma.practise.dto.slk;

import src.main.java.com.cherrysigma.practise.model.Link;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 创建短链接响应DTO
 */
@Data
@Builder
public class CreateLinkResponse {
    private String shortCode;
    private String longUrl;
    private String shortUrl;
    private LocalDateTime createTime;
    private LocalDateTime expireTime;
    private String description;
    private Boolean hasPassword;
    private Boolean hasIpLimit;
    private java.util.List<String> tags;

    public static CreateLinkResponse fromLink(Link link, String baseUrl) {
        return CreateLinkResponse.builder()
            .shortCode(link.getShortCode())
            .longUrl(link.getLongUrl())
            .shortUrl(baseUrl + "/r/" + link.getShortCode())
            .createTime(link.getCreateTime())
            .expireTime(link.getExpireTime())
            .description(link.getDescription())
            .tags(link.getTags())
            .hasPassword(link.hasPassword())
            .hasIpLimit(link.hasIpLimit())
            .build();
    }
}
