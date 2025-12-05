package src.main.java.com.cherrysigma.practise.dto.slk;

import src.main.java.com.cherrysigma.practise.model.Link;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 短链接详情响应DTO
 */
@Data
@Builder
public class LinkDetailResponse {
    private String shortCode;
    private String longUrl;
    private String shortUrl;
    private LocalDateTime createTime;
    private LocalDateTime expireTime;
    private String createdBy;
    private String description;
    private Long accessCount;
    private Integer status;
    private Boolean hasPassword;
    private Boolean hasIpLimit;
    private java.util.List<String> tags;

    public static LinkDetailResponse fromLink(Link link, String baseUrl) {
        return LinkDetailResponse.builder()
            .shortCode(link.getShortCode())
            .longUrl(link.getLongUrl())
            .shortUrl(baseUrl + "/r/" + link.getShortCode())
            .createTime(link.getCreateTime())
            .expireTime(link.getExpireTime())
            .createdBy(link.getCreatedBy())
            .description(link.getDescription())
            .tags(link.getTags())
            .accessCount(link.getAccessCount())
            .status(link.getStatus())
            .hasPassword(link.hasPassword())
            .hasIpLimit(link.hasIpLimit())
            .build();
    }
}
