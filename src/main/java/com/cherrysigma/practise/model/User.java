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

/**
 * 用户实体类（MongoDB 版本）
 * 对应 MongoDB 集合：users
 *
 * 功能说明：
 * - 提供基本的登录注册功能
 * - 用户名作为 Link.createdBy 的关联字段
 * - 支持用户管理自己的短链接面板
 */
@Document(collection = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * MongoDB 主键ID
     */
    @Id
    private String id;

    /**
     * 用户名（唯一标识）
     * 用于登录和关联 Link.createdBy
     * 3-20个字符，字母数字下划线
     */
    @Indexed(unique = true)
    @Field("username")
    private String username;

    /**
     * 登录密码（加密存储）
     * 应使用 BCrypt 等算法加密
     * 前端传输时也应加密（如RSA）
     */
    @Field("password")
    private String password;

    /**
     * 邮箱地址（唯一）
     * 用于找回密码、通知等功能
     */
    @Indexed(unique = true)
    @Field("email")
    private String email;

    /**
     * 昵称/显示名称
     * 用于前端展示，可以包含中文
     */
    @Field("nickname")
    private String nickname;

    /**
     * 注册时间
     */
    @Field("register_time")
    private LocalDateTime registerTime;

    /**
     * 最后登录时间
     */
    @Field("last_login_time")
    private LocalDateTime lastLoginTime;

    /**
     * 账户状态
     * 1 = 正常
     * 0 = 禁用（管理员封禁）
     * 2 = 待激活（邮箱验证）
     */
    @Field("status")
    @Builder.Default
    private Integer status = 1;

    /**
     * 用户角色
     * ROLE_USER = 普通用户
     * ROLE_ADMIN = 管理员
     */
    @Field("role")
    @Builder.Default
    private String role = "ROLE_USER";

    /**
     * 用户创建的短链接总数
     * 可用于统计和限制
     */
    @Field("link_count")
    @Builder.Default
    private Long linkCount = 0L;

    /**
     * 头像URL（可选）
     */
    @Field("avatar")
    private String avatar;

    /**
     * 个人简介（可选）
     */
    @Field("bio")
    private String bio;

    /**
     * 判断账户是否可用
     */
    public boolean isActive() {
        return status == 1;
    }

    /**
     * 判断是否为管理员
     */
    public boolean isAdmin() {
        return "ROLE_ADMIN".equals(role);
    }

    /**
     * 增加短链接计数
     */
    public void incrementLinkCount() {
        if (this.linkCount == null) {
            this.linkCount = 0L;
        }
        this.linkCount++;
    }

    /**
     * 减少短链接计数
     */
    public void decrementLinkCount() {
        if (this.linkCount != null && this.linkCount > 0) {
            this.linkCount--;
        }
    }

    /**
     * 初始化默认值
     */
    public void initDefaults() {
        if (this.registerTime == null) {
            this.registerTime = LocalDateTime.now();
        }
        if (this.linkCount == null) {
            this.linkCount = 0L;
        }
        if (this.status == null) {
            this.status = 1;
        }
        if (this.role == null) {
            this.role = "ROLE_USER";
        }
    }
}