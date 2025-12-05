package src.main.java.com.cherrysigma.practise.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("network_interfaces")
public class NetworkInterface {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("report_id")
    private Long reportId;

    @TableField("name")
    private String name;

    @TableField("ip_address")
    private String ipAddress;

    @TableField("mac_address")
    private String macAddress;
}