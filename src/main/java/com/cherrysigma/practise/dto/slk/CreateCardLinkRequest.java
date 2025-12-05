package src.main.java.com.cherrysigma.practise.dto.slk;

import lombok.Data;

/**
 * 创建卡片链接请求DTO
 */
@Data
public class CreateCardLinkRequest {
    
    /**
     * 长链接URL（必填）
     */
    private String longUrl;
    
    /**
     * 卡片标题（必填）
     */
    private String title;
    
    /**
     * 卡片副标题（可选）
     */
    private String subtitle;
    
    /**
     * 卡片描述（可选）
     */
    private String description;
    
    /**
     * 是否使用默认图片（可选，默认false）
     */
    private Boolean useDefaultImage;
    
    /**
     * 卡片封面图片URL（useDefaultImage为false时必填）
     */
    private String coverImage;
    
    /**
     * 是否开启直跳（可选，默认false）
     * true: 不停留在跳转页，直接进入落地页
     * false: 显示跳转页
     */
    private Boolean directJump;
    
    /**
     * 卡片类型（可选，默认general）
     * recruit: 招新
     * activity: 活动
     * general: 通用
     */
    private String cardType;
    
    /**
     * 目标平台（可选，默认other）
     * wechat: 微信
     * qq: QQ
     * xuexitong: 学习通
     * other: 其他
     */
    private String targetPlatform;
    
    /**
     * 创建者（可选）
     */
    private String createdBy;
    
    /**
     * 备注（可选）
     */
    private String remarks;
}

