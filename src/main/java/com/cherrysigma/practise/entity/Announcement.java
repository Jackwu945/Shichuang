package com.cherrysigma.practise.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Announcement {
    private Integer id;
    private String title;
    private String content;
    private LocalDateTime createdTime;
    private Integer creatorId;
    private String creatorName;
    private LocalDateTime updatedTime;
    private boolean active;
}