package com.cherrysigma.practise.entity;

public enum AnnouncementCategory {
    JAVA("java", "Java"),
    FRONTEND("frontend", "前端"),
    BACKEND("backend", "后端"),
    PYTHON("python", "Python");

    private final String code;
    private final String description;

    AnnouncementCategory(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static AnnouncementCategory fromCode(String code) {
        for (AnnouncementCategory category : values()) {
            if (category.code.equals(code)) {
                return category;
            }
        }
        throw new IllegalArgumentException("未知的公告分类代码: " + code);
    }
}