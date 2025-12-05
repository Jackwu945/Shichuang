package src.main.java.com.cherrysigma.practise.dto.slk;

import lombok.Builder;
import lombok.Data;

/**
 * 短链接统计响应DTO
 */
@Data
@Builder
public class LinkStatisticsResponse {
    private String shortCode;
    private Long accessCount;  // 总访问次数
    private Long pv;           // 页面浏览量
    private Long uv;           // 独立访客数
}

