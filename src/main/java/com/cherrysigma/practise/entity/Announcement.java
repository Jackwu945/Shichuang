package src.main.java.com.cherrysigma.practise.entity;

    import lombok.AllArgsConstructor;
    import lombok.Data;
    import lombok.NoArgsConstructor;

    import java.time.LocalDateTime;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class Announcement {
        private Integer id;

        private String title;

        private String content;

        private boolean active;

        private LocalDateTime created_time;

        private Integer creatorId;

        private String creator_name;

        private LocalDateTime updatedTime;
    }