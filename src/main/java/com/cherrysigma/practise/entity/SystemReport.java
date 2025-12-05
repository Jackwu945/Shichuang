package src.main.java.com.cherrysigma.practise.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("system_reports")
public class SystemReport {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("report_time")
    private LocalDateTime reportTime;

    @TableField("client_start_time")
    private LocalDateTime clientStartTime;

    @TableField("server_receive_time")
    private LocalDateTime serverReceiveTime;

    // System information
    @TableField("os_name")
    private String osName;

    @TableField("os_version")
    private String osVersion;

    @TableField("host_name")
    private String hostName;

    @TableField("user_name")
    private String userName;

    @TableField("system_architecture")
    private String systemArchitecture;

    // Hardware information
    @TableField("cpu_model")
    private String cpuModel;

    @TableField("cpu_cores")
    private Integer cpuCores;

    @TableField("total_memory")
    private Long totalMemory;

    @TableField("free_memory")
    private Long freeMemory;

    @TableField("total_disk_space")
    private Long totalDiskSpace;

    @TableField("free_disk_space")
    private Long freeDiskSpace;

    // Network information
    @TableField("default_gateway")
    private String defaultGateway;

    @TableField("is_connected")
    private Boolean isConnected;

    @TableField("ping_latency")
    private Long pingLatency;

    // Client tracking
    @TableField("client_ip")
    private String clientIp;

    @TableField("user_agent")
    private String userAgent;

    // Related data - not in main table
    @TableField(exist = false)
    private List<NetworkInterface> networkInterfaces;

    @TableField(exist = false)
    private List<String> dnsServers;
}