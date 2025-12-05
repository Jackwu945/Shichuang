package src.main.java.com.cherrysigma.practise.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class SystemReportRequest {
    @NotNull(message = "客户端启动时间不能为空")
    private LocalDateTime clientStartTime;

    @NotNull(message = "上报时间不能为空")
    private LocalDateTime reportTime;

    // System Info
    private String osName;
    private String osVersion;
    private String hostName;
    private String userName;
    private String systemArchitecture;

    // Hardware Info
    private String cpuModel;
    private Integer cpuCores;
    private Long totalMemory;
    private Long freeMemory;
    private Long totalDiskSpace;
    private Long freeDiskSpace;

    // Network Info
    private List<NetworkInterfaceDTO> networkInterfaces;
    private String defaultGateway;
    private List<String> dnsServers;
    private Boolean isConnected;
    private Long pingLatency;
}