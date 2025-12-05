package src.main.java.com.cherrysigma.practise.dto.slk;

import src.main.java.com.cherrysigma.practise.model.CardLink;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 卡片链接响应DTO
 */
@Data
@Builder
public class CardLinkResponse {
    
    private String id;
    private String shortCode;
    private String shortUrl;
    private String longUrl;
    private String title;
    private String subtitle;
    private String description;
    private String coverImage;
    private Boolean useDefaultImage;
    private Boolean directJump;
    private String cardType;
    private String qrCodeUrl;
    private String targetPlatform;
    private String createdBy;
    private String remarks;
    private LocalDateTime createTime;
    
    /**
     * 从CardLink实体转换为响应DTO
     */
    public static CardLinkResponse fromCardLink(CardLink cardLink, String baseUrl, String longUrl) {
        return CardLinkResponse.builder()
            .id(cardLink.getId())
            .shortCode(cardLink.getShortCode())
            .shortUrl(baseUrl + "/c/" + cardLink.getShortCode())
            .longUrl(longUrl)
            .title(cardLink.getTitle())
            .subtitle(cardLink.getSubtitle())
            .description(cardLink.getDescription())
            .coverImage(cardLink.getCoverImage())
            .useDefaultImage(cardLink.getUseDefaultImage())
            .directJump(cardLink.getDirectJump())
            .cardType(cardLink.getCardType())
            .qrCodeUrl(cardLink.getQrCodeUrl())
            .targetPlatform(cardLink.getTargetPlatform())
            .createdBy(cardLink.getCreatedBy())
            .remarks(cardLink.getRemarks())
            .createTime(cardLink.getCreateTime())
            .build();
    }
}

