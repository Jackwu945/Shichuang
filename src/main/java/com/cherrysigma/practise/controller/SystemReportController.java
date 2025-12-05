package src.main.java.com.cherrysigma.practise.controller;

import src.main.java.com.cherrysigma.practise.dto.SystemReportRequest;
import src.main.java.com.cherrysigma.practise.dto.SystemReportResponse;
import src.main.java.com.cherrysigma.practise.entity.NetworkInterface;
import src.main.java.com.cherrysigma.practise.entity.SystemReport;
import src.main.java.com.cherrysigma.practise.service.SystemReportService;
import src.main.java.com.cherrysigma.practise.vo.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class SystemReportController {

    @Autowired
    private SystemReportService systemReportService;

    @GetMapping
    public ApiResponse<List<SystemReport>> getAllReports() {
        try {
            List<SystemReport> reports = systemReportService.getAllSystemReports();
            return ApiResponse.success(reports);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取系统报告列表失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    public ApiResponse<SystemReport> getReportById(@PathVariable Long id) {
        try {
            SystemReport report = systemReportService.getSystemReportById(id);
            if (report == null) {
                return ApiResponse.error(404, "系统报告不存在");
            }
            return ApiResponse.success(report);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取系统报告失败: " + e.getMessage());
        }
    }

    @PostMapping
    public ApiResponse<SystemReportResponse> createReport(
            @Valid @RequestBody SystemReportRequest request,
            HttpServletRequest httpRequest) {
        try {
            String clientIp = httpRequest.getRemoteAddr();
            String userAgent = httpRequest.getHeader("User-Agent");

            SystemReportResponse response = systemReportService.createSystemReport(
                    request, clientIp, userAgent);

            return ApiResponse.success(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("创建系统报告失败: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> updateReport(@PathVariable Long id, @RequestBody SystemReport report) {
        try {
            report.setId(id);
            boolean success = systemReportService.updateSystemReport(report);
            if (success) {
                return ApiResponse.success("系统报告更新成功", null);
            } else {
                return ApiResponse.error("系统报告更新失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("系统报告更新失败: " + e.getMessage());
        }
    }

    @GetMapping(value = "/view/{id}", produces = MediaType.TEXT_HTML_VALUE)
    public String viewReportAsHtml(@PathVariable Long id) {
        try {
            SystemReport report = systemReportService.getSystemReportById(id);
            if (report == null) {
                return "<html><body><h1>Error: Report not found</h1></body></html>";
            }

            StringBuilder html = new StringBuilder();
            html.append("<!DOCTYPE html>\n")
                .append("<html>\n")
                .append("<head>\n")
                .append("    <title>System Report: ").append(report.getId()).append("</title>\n")
                .append("    <style>\n")
                .append("        body { font-family: Arial, sans-serif; line-height: 1.6; margin: 20px; }\n")
                .append("        .container { max-width: 1000px; margin: 0 auto; }\n")
                .append("        h1 { color: #333; border-bottom: 1px solid #eee; padding-bottom: 10px; }\n")
                .append("        .section { margin-bottom: 20px; padding: 15px; border: 1px solid #ddd; border-radius: 5px; }\n")
                .append("        .section h2 { margin-top: 0; color: #444; }\n")
                .append("        table { width: 100%; border-collapse: collapse; }\n")
                .append("        th, td { text-align: left; padding: 8px; border-bottom: 1px solid #ddd; }\n")
                .append("        th { background-color: #f5f5f5; }\n")
                .append("        .meter { background-color: #e0e0e0; height: 20px; border-radius: 10px; }\n")
                .append("        .meter-fill { background-color: #4CAF50; height: 20px; border-radius: 10px; }\n")
                .append("    </style>\n")
                .append("</head>\n")
                .append("<body>\n")
                .append("    <div class=\"container\">\n")
                .append("        <h1>System Report #").append(report.getId()).append("</h1>\n")

                // System Information Section
                .append("        <div class=\"section\">\n")
                .append("            <h2>System Information</h2>\n")
                .append("            <table>\n")
                .append("                <tr><th>Host Name</th><td>").append(report.getHostName()).append("</td></tr>\n")
                .append("                <tr><th>User Name</th><td>").append(report.getUserName()).append("</td></tr>\n")
                .append("                <tr><th>OS</th><td>").append(report.getOsName()).append(" ").append(report.getOsVersion()).append("</td></tr>\n")
                .append("                <tr><th>Architecture</th><td>").append(report.getSystemArchitecture()).append("</td></tr>\n")
                .append("                <tr><th>Report Time</th><td>").append(report.getReportTime()).append("</td></tr>\n")
                .append("                <tr><th>Server Receive Time</th><td>").append(report.getServerReceiveTime()).append("</td></tr>\n")
                .append("            </table>\n")
                .append("        </div>\n")

                // Hardware Information Section
                .append("        <div class=\"section\">\n")
                .append("            <h2>Hardware Information</h2>\n")
                .append("            <table>\n")
                .append("                <tr><th>CPU Model</th><td>").append(report.getCpuModel()).append("</td></tr>\n")
                .append("                <tr><th>CPU Cores</th><td>").append(report.getCpuCores()).append("</td></tr>\n");
                try {
                    // Memory Usage Bar
                    long memoryUsed = report.getTotalMemory() - report.getFreeMemory();
                    double memoryPercentage = (double) memoryUsed / report.getTotalMemory() * 100;

                    html.append("                <tr><th>Memory Usage</th><td>\n")
                            .append("                    <div class=\"meter\">\n")
                            .append("                        <div class=\"meter-fill\" style=\"width: ").append(memoryPercentage).append("%;\"></div>\n")
                            .append("                    </div>\n")
                            .append("                    ").append(formatBytes(memoryUsed)).append(" / ").append(formatBytes(report.getTotalMemory()))
                            .append(" (").append(String.format("%.1f", memoryPercentage)).append("%)")
                            .append("                </td></tr>\n");

                    // Disk Usage Bar
                    long diskUsed = report.getTotalDiskSpace() - report.getFreeDiskSpace();
                    double diskPercentage = (double) diskUsed / report.getTotalDiskSpace() * 100;

                    html.append("                <tr><th>Disk Usage</th><td>\n")
                            .append("                    <div class=\"meter\">\n")
                            .append("                        <div class=\"meter-fill\" style=\"width: ").append(diskPercentage).append("%;\"></div>\n")
                            .append("                    </div>\n")
                            .append("                    ").append(formatBytes(diskUsed)).append(" / ").append(formatBytes(report.getTotalDiskSpace()))
                            .append(" (").append(String.format("%.1f", diskPercentage)).append("%)")
                            .append("                </td></tr>\n")
                            .append("            </table>\n")
                            .append("        </div>\n")

                            // Network Information Section
                            .append("        <div class=\"section\">\n")
                            .append("            <h2>Network Information</h2>\n")
                            .append("            <table>\n")
                            .append("                <tr><th>Default Gateway</th><td>").append(report.getDefaultGateway()).append("</td></tr>\n")
                            .append("                <tr><th>Internet Connection</th><td>").append(report.getIsConnected() ? "Connected" : "Disconnected").append("</td></tr>\n")
                            .append("                <tr><th>Ping Latency</th><td>").append(report.getPingLatency() > 0 ? report.getPingLatency() + " ms" : "N/A").append("</td></tr>\n")
                            .append("                <tr><th>Client IP</th><td>").append(report.getClientIp()).append("</td></tr>\n")
                            .append("            </table>\n")
                            .append("        </div>\n");
                } catch (Exception e) {
                    html.append("        <div class=\"container\">\n");
                }

            String osInfo = "Unknown OS";
            String browserInfo = "Unknown Browser";

            String userAgent = report.getUserAgent() != null ? report.getUserAgent() : "Unknown";
            if (userAgent.contains("Windows")) {
                osInfo = "Windows";
            } else if (userAgent.contains("Mac")) {
                osInfo = "macOS";
            } else if (userAgent.contains("Linux")) {
                osInfo = "Linux";
            }

            if (userAgent.contains("Chrome")) {
                browserInfo = "Chrome";
            } else if (userAgent.contains("Firefox")) {
                browserInfo = "Firefox";
            } else if (userAgent.contains("Safari") && !userAgent.contains("Chrome")) {
                browserInfo = "Safari";
            }

            html.append("        <div class=\"section\">\n")
                    .append("            <h2>Client Information</h2>\n")
                    .append("            <table>\n")
                    .append("                <tr><th>User-Agent</th><td>").append(userAgent).append("</td></tr>\n")
                    .append("                <tr><th>Operating System</th><td>").append(osInfo).append("</td></tr>\n")
                    .append("                <tr><th>Browser</th><td>").append(browserInfo).append("</td></tr>\n")
                    .append("            </table>\n")
                    .append("        </div>\n");


            // Network Interfaces Section
                if (report.getNetworkInterfaces() != null && !report.getNetworkInterfaces().isEmpty()) {
                    html.append("        <div class=\"section\">\n")
                        .append("            <h2>Network Interfaces</h2>\n")
                        .append("            <table>\n")
                        .append("                <tr><th>Name</th><th>IP Address</th><th>MAC Address</th></tr>\n");

                    for (NetworkInterface nic : report.getNetworkInterfaces()) {
                        html.append("                <tr><td>").append(nic.getName()).append("</td><td>")
                            .append(nic.getIpAddress()).append("</td><td>")
                            .append(nic.getMacAddress()).append("</td></tr>\n");
                    }

                    html.append("            </table>\n")
                        .append("        </div>\n");
                }

                // DNS Servers Section
                if (report.getDnsServers() != null && !report.getDnsServers().isEmpty()) {
                    html.append("        <div class=\"section\">\n")
                        .append("            <h2>DNS Servers</h2>\n")
                        .append("            <ul>\n");

                    for (String dns : report.getDnsServers()) {
                        html.append("                <li>").append(dns).append("</li>\n");
                    }

                    html.append("            </ul>\n")
                        .append("        </div>\n");
                }

                html.append("    </div>\n")
                    .append("</body>\n")
                    .append("</html>");

            return html.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return "<html><body><h1>Error generating report</h1><p>" + e.getMessage() + "</p></body></html>";
        }
    }

    /**
     * Helper method to format bytes into a human-readable format
     */
    private String formatBytes(long bytes) {
        String[] units = {"B", "KB", "MB", "GB", "TB"};
        int unitIndex = 0;
        double size = bytes;

        while (size > 1024 && unitIndex < units.length - 1) {
            size /= 1024;
            unitIndex++;
        }

        return String.format("%.2f %s", size, units[unitIndex]);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteReport(@PathVariable Long id) {
        try {
            boolean success = systemReportService.deleteSystemReport(id);
            if (success) {
                return ApiResponse.success("系统报告删除成功", null);
            } else {
                return ApiResponse.error("系统报告删除失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("系统报告删除失败: " + e.getMessage());
        }
    }

    @GetMapping("/host/{hostName}")
    public ApiResponse<List<SystemReport>> getReportsByHostName(@PathVariable String hostName) {
        try {
            List<SystemReport> reports = systemReportService.getSystemReportsByHostName(hostName);
            return ApiResponse.success(reports);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取主机报告失败: " + e.getMessage());
        }
    }

    @GetMapping("/user/{userName}")
    public ApiResponse<List<SystemReport>> getReportsByUserName(@PathVariable String userName) {
        try {
            List<SystemReport> reports = systemReportService.getSystemReportsByUserName(userName);
            return ApiResponse.success(reports);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取用户报告失败: " + e.getMessage());
        }
    }

    @GetMapping("/time-range")
    public ApiResponse<List<SystemReport>> getReportsByTimeRange(
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        try {
            List<SystemReport> reports = systemReportService.getSystemReportsByTimeRange(startTime, endTime);
            return ApiResponse.success(reports);
        } catch (Exception e) {
            e.printStackTrace();
            return ApiResponse.error("获取时间范围内的报告失败: " + e.getMessage());
        }
    }
}