package src.main.java.com.cherrysigma.practise.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    private Integer id;
    private String username;
    private String email;
    private String phone;
    private String password;
    private String salt;

    @TableField("identitycard")
    private String identityCard;

    private String enterprise;
    private String school;

    @TableField("class_name")
    private String className;

    @TableField("email_verified")
    private Boolean emailVerified;

    @TableField("phone_verified")
    private Boolean phoneVerified;

    @TableField("identity_verified")
    private Boolean identityVerified;

    private String role;

    @TableField("last_login")
    private LocalDateTime lastLogin;

    @TableField("created_at")
    private LocalDateTime createdAt;

    @TableField("updated_at")
    private LocalDateTime updatedAt;

    private Boolean enabled;

    @TableField("avatar_url")
    private String avatarUrl;

    // Backward-compatible accessor for MyBatis or any code expecting property named 'avatar_Url'
    public String getAvatar_Url() {
        return this.avatarUrl;
    }

    public void setAvatar_Url(String avatar_Url) {
        this.avatarUrl = avatar_Url;
    }
}
