package com.cherrysigma.practise.entity;

public enum AnnouncementStatus {
    DRAFT(-1, "草稿"),
    PENDING(0, "待审核"),
    APPROVED(1, "已通过"),
    REJECTED(2, "已拒绝");

    private final int code;
    private final String description;

    AnnouncementStatus(int code, String description) {
        this.code = code;
        this.description = description;
    }

    public int getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static AnnouncementStatus fromCode(int code) {
        for (AnnouncementStatus status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        throw new IllegalArgumentException("未知的公告状态代码: " + code);
    }
}