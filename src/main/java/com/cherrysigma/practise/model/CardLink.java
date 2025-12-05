package src.main.java.com.cherrysigma.practise.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * 卡片链接实体类
 * 用于社团招新、活动推广等场景
 * 支持图片展示、二维码生成、直跳设置
 */
@Document(collection = "card_links")
@Data
public class CardLink {

    @Id
    private String id;

    /**
     * 短链接编码（关联到Link表）
     */
    @Indexed(unique = true)
    @Field("short_code")
    private String shortCode;

    /**
     * 卡片标题
     */
    @Field("title")
    private String title;

    /**
     * 卡片副标题
     */
    @Field("subtitle")
    private String subtitle;

    /**
     * 卡片描述
     */
    @Field("description")
    private String description;

    /**
     * 卡片封面图片URL
     */
    @Field("cover_image")
    private String coverImage;

    /**
     * 是否使用默认图片
     */
    @Field("use_default_image")
    private Boolean useDefaultImage;

    /**
     * 是否开启直跳（不停留在跳转页）
     */
    @Field("direct_jump")
    private Boolean directJump;

    /**
     * 卡片类型：recruit(招新)、activity(活动)、general(通用)
     */
    @Field("card_type")
    private String cardType;

    /**
     * 二维码URL
     */
    @Field("qr_code_url")
    private String qrCodeUrl;

    /**
     * 目标平台：wechat(微信)、qq(QQ)、xuexitong(学习通)、other(其他)
     */
    @Field("target_platform")
    private String targetPlatform;

    /**
     * 创建时间
     */
    @Field("create_time")
    private LocalDateTime createTime;

    /**
     * 创建者
     */
    @Field("created_by")
    private String createdBy;

    /**
     * 备注信息
     */
    @Field("remarks")
    private String remarks;

    /**
     * 建造者模式实现
     */
    public static class Builder {
        private CardLink cardLink;

        public Builder() {
            cardLink = new CardLink();
            // 设置默认值
            cardLink.useDefaultImage = false;
            cardLink.directJump = false;
            cardLink.cardType = "general";
            cardLink.targetPlatform = "other";
            cardLink.createTime = LocalDateTime.now();
        }

        public Builder shortCode(String shortCode) {
            cardLink.shortCode = shortCode;
            return this;
        }

        public Builder title(String title) {
            cardLink.title = title;
            return this;
        }

        public Builder subtitle(String subtitle) {
            cardLink.subtitle = subtitle;
            return this;
        }

        public Builder description(String description) {
            cardLink.description = description;
            return this;
        }

        public Builder coverImage(String coverImage) {
            cardLink.coverImage = coverImage;
            return this;
        }

        public Builder useDefaultImage(Boolean useDefaultImage) {
            cardLink.useDefaultImage = useDefaultImage;
            return this;
        }

        public Builder directJump(Boolean directJump) {
            cardLink.directJump = directJump;
            return this;
        }

        public Builder cardType(String cardType) {
            cardLink.cardType = cardType;
            return this;
        }

        public Builder qrCodeUrl(String qrCodeUrl) {
            cardLink.qrCodeUrl = qrCodeUrl;
            return this;
        }

        public Builder targetPlatform(String targetPlatform) {
            cardLink.targetPlatform = targetPlatform;
            return this;
        }

        public Builder createdBy(String createdBy) {
            cardLink.createdBy = createdBy;
            return this;
        }

        public Builder remarks(String remarks) {
            cardLink.remarks = remarks;
            return this;
        }

        /**
         * 构建卡片链接对象
         * 在构建前进行必要的验证
         */
        public CardLink build() {
            // 必填字段验证
            if (cardLink.shortCode == null || cardLink.shortCode.trim().isEmpty()) {
                throw new IllegalArgumentException("短链接编码不能为空");
            }
            if (cardLink.title == null || cardLink.title.trim().isEmpty()) {
                throw new IllegalArgumentException("卡片标题不能为空");
            }

            // 如果使用默认图片，设置默认图片URL
            if (Boolean.TRUE.equals(cardLink.useDefaultImage)) {
                cardLink.coverImage = getDefaultImageByType(cardLink.cardType);
            }

            return cardLink;
        }

        /**
         * 根据卡片类型获取默认图片
         */
        private String getDefaultImageByType(String type) {
            return switch (type) {
                case "recruit" -> "/images/default/recruit.png";
                case "activity" -> "/images/default/activity.png";
                default -> "/images/default/general.png";
            };
        }
    }

    /**
     * 静态工厂方法，返回Builder实例
     */
    public static Builder builder() {
        return new Builder();
    }
}

