package src.main.java.com.cherrysigma.practise.entity;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;

public class TicketReply {
    @Setter
    private Integer id;
    @Setter
    private Integer ticketId;
    @Setter
    @Getter
    private Integer userId;
    private String content;
    private Date createTime;
    @Setter
    private Integer status; // Added missing status field

    // Add getters and setters for status
    public Integer getStatus() {
        return status;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    @Setter
    private Date updateTime;

    // Getters and setters
    public Integer getId() {
        return id;
    }

    public Integer getTicketId() {
        return ticketId;
    }


    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }
}