package src.main.java.com.cherrysigma.practise.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("code_executions")
public class CodeExecution {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private Long problemId;

    private String language;

    private String code;

    private String status;

    private String output;

    private String error;

    private Long executionTime;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}