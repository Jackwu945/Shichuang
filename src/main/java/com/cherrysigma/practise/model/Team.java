package src.main.java.com.cherrysigma.practise.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 团队实体（存储于 MongoDB）
 * 集合名：teams
 *
 * 字段：
 * - id: 主键
 * - name: 团队名称
 * - ownerId: 创建者用户 id
 * - members: 团队成员的用户名列表（包含 owner）
 * - invites: 被邀请但尚未接受的用户名列表
 * - createdAt: 创建时间
 */
@Document(collection = "teams")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Team {

    @Id
    private String id;

    @Field("name")
    private String name;

    @Field("owner_id")
    private String ownerId;

    @Field("members")
    @Builder.Default
    private List<String> members = new ArrayList<>();

    @Field("invites")
    @Builder.Default
    private List<String> invites = new ArrayList<>();

    @Field("created_at")
    private LocalDateTime createdAt;

    public void addMember(String username) {
        if (this.members == null) this.members = new ArrayList<>();
        if (!this.members.contains(username)) this.members.add(username);
    }

    public void removeInvite(String username) {
        if (this.invites == null) return;
        this.invites.remove(username);
    }

}
