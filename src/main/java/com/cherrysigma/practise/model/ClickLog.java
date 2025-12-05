package src.main.java.com.cherrysigma.practise.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

/**
 * 访问日志实体类（MongoDB版本）
 * 对应 MongoDB 集合：click_log
 *
 * 用途：
 * 1. 记录每次短链接访问
 * 2. 支持UV/PV统计
 * 3. 为IpLimitDecorator提供降级查询（Redis不可用时）
 */
@Document(collection = "click_log")
@CompoundIndex(name = "code_time_idx", def = "{'short_code': 1, 'access_time': -1}")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClickLog {

    /**
     * MongoDB 主键ID
     */
    @Id
    private String id;

    /**
     * 短链接编码
     */
    @Indexed
    @Field("short_code")
    private String shortCode;

    /**
     * 访问者IP地址
     */
    @Field("ip_address")
    private String ipAddress;

    /**
     * 浏览器User-Agent信息
     */
    @Field("user_agent")
    private String userAgent;

    /**
     * 访问时间
     */
    @Indexed
    @Field("access_time")
    private LocalDateTime accessTime;

    /**
     * 来源页面（Referer）
     */
    @Field("referer")
    private String referer;

    /**
     * 便捷方法：从HTTP请求头创建ClickLog
     */
    public static ClickLog create(String shortCode, String ipAddress,
                                  String userAgent, String referer) {
        return ClickLog.builder()
                .shortCode(shortCode)
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .referer(referer)
                .accessTime(LocalDateTime.now())
                .build();
    }
}

