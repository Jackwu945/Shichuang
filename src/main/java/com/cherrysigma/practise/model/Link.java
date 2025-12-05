package src.main.java.com.cherrysigma.practise.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 短链接实体类（MongoDB 版本）
 * 对应 MongoDB 集合：links
 *
 * 支持装饰器模式的功能字段：
 * - password: 密码保护（PasswordDecorator使用）
 * - ipLimit: IP访问限制（IpLimitDecorator使用）
 */
@Document(collection = "links")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Link {

    /**
     * MongoDB 主键ID
     * 自动生成 ObjectId
     */
    @Id
    private String id;

    /**
     * 短链接编码（唯一标识）
     * 例如: "abc123"
     * 访问路径: http://domain.com/r/abc123
     */
    @Indexed(unique = true)
    @Field("short_code")
    private String shortCode;

    /**
     * 原始长链接URL
     * 用户输入的完整URL地址
     */
    @Field("long_url")
    private String longUrl;

    /**
     * 创建时间
     * 自动设置为当前时间
     */
    @Field("create_time")
    private LocalDateTime createTime;

    /**
     * 过期时间
     * null表示永久有效
     * 设置后到期自动失效
     */
    @Field("expire_time")
    private LocalDateTime expireTime;

    /**
     * 创建者标识
     * 可以是用户ID、用户名或其他标识
     * 用于追踪链接所有者
     */
    @Field("created_by")
    private String createdBy;

    /**
     * 链接描述
     * 用户自定义的链接说明
     */
    @Field("description")
    private String description;

    /**
     * 累计访问次数
     * 注意：实际生产环境建议使用Redis计数，定期同步到数据库
     * 初始值为0
     */
    @Field("access_count")
    @Builder.Default
    private Long accessCount = 0L;

    /**
     * 短链接状态
     * 1 = 正常（可访问）
     * 0 = 禁用（管理员手动禁用）
     * 2 = 过期（超过expire_time自动设置）
     */
    @Field("status")
    @Builder.Default
    private Integer status = 1;

    /**
     * 访问密码（装饰器模式 - PasswordDecorator）
     * null或空字符串表示无密码保护
     * 非空时需要输入正确密码才能访问
     *
     * 注意：实际项目应使用BCrypt等加密算法存储
     * 当前为演示需要使用明文（已在Decorator中注释说明）
     */
    @Field("password")
    private String password;

    /**
     * IP访问限制次数（装饰器模式 - IpLimitDecorator）
     * null或0表示不限制
     * >0时表示单个IP在24小时内最多访问的次数
     *
     * 使用场景：
     * - 防止恶意刷量
     * - 限制爬虫访问
     * - 控制流量消耗
     */
    @Field("ip_limit")
    private Integer ipLimit;

    /**
     * 标签列表
     * 用于对短链接进行分类（如：news, promo, social）
     */
    @Field("tags")
    @Builder.Default
    private List<String> tags = new ArrayList<>();

    /**
     * 判断短链接是否已过期
     *
     * @return true表示已过期，false表示未过期或永久有效
     */
    public boolean isExpired() {
        return expireTime != null && expireTime.isBefore(LocalDateTime.now());
    }

    /**
     * 判断是否设置了密码保护
     *
     * @return true表示需要密码验证
     */
    public boolean hasPassword() {
        return password != null && !password.trim().isEmpty();
    }

    /**
     * 判断是否设置了IP访问限制
     *
     * @return true表示有IP限制
     */
    public boolean hasIpLimit() {
        return ipLimit != null && ipLimit > 0;
    }

    /**
     * 判断短链接是否可用（未禁用且未过期）
     *
     * @return true表示可正常使用
     */
    public boolean isActive() {
        return status == 1 && !isExpired();
    }

    /**
     * 增加访问计数
     * 注意：生产环境应该通过Redis异步更新
     */
    public void incrementAccessCount() {
        if (this.accessCount == null) {
            this.accessCount = 0L;
        }
        this.accessCount++;
    }

    /**
     * 初始化默认值（在保存前调用）
     */
    public void initDefaults() {
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
        if (this.accessCount == null) {
            this.accessCount = 0L;
        }
        if (this.status == null) {
            this.status = 1;
        }
    }

    /**
     * 判断是否有标签
     */
    public boolean hasTags() {
        return this.tags != null && !this.tags.isEmpty();
    }
}
