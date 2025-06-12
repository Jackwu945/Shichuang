package com.cherrysigma.practise.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AnnouncementReviewDTO {
    @NotNull(message = "审核结果不能为空")
    private Boolean approved; // true-通过, false-拒绝

    private String reviewComment; // 审核备注

    private Boolean publishImmediately = false; // 是否立即发布
}