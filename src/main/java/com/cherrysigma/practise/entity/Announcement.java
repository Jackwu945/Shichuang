package com.cherrysigma.practise.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private String category; // 公告分类
    private Integer status; // 审核状态：0-草稿, 1-待审核, 2-已通过, 3-已拒绝
    private Integer creatorId;
    private String creatorName;
    private Integer reviewerId; // 审核人ID
    private String reviewerName; // 审核人姓名
    private LocalDateTime reviewTime; // 审核时间
    private String reviewComment; // 审核备注/拒绝原因
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private boolean active;

    // 便捷方法
    public AnnouncementStatus getStatusEnum() {
        return status != null ? AnnouncementStatus.fromCode(status) : AnnouncementStatus.DRAFT;
    }

    public void setStatusEnum(AnnouncementStatus statusEnum) {
        this.status = statusEnum.getCode();
    }

    public AnnouncementCategory getCategoryEnum() {
        return category != null ? AnnouncementCategory.fromCode(category) : null;
    }

    public void setCategoryEnum(AnnouncementCategory categoryEnum) {
        this.category = categoryEnum.getCode();
    }
}