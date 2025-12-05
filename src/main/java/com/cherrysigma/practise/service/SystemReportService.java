package src.main.java.com.cherrysigma.practise.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import src.main.java.com.cherrysigma.practise.dao.DnsServerMapper;
import src.main.java.com.cherrysigma.practise.dao.NetworkInterfaceMapper;
import src.main.java.com.cherrysigma.practise.dao.SystemReportMapper;
import src.main.java.com.cherrysigma.practise.dto.NetworkInterfaceDTO;
import src.main.java.com.cherrysigma.practise.dto.SystemReportRequest;
import src.main.java.com.cherrysigma.practise.dto.SystemReportResponse;
import src.main.java.com.cherrysigma.practise.entity.DnsServer;
import src.main.java.com.cherrysigma.practise.entity.NetworkInterface;
import src.main.java.com.cherrysigma.practise.entity.SystemReport;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SystemReportService {

    @Autowired
    private SystemReportMapper systemReportMapper;

    @Autowired
    private NetworkInterfaceMapper networkInterfaceMapper;

    @Autowired
    private DnsServerMapper dnsServerMapper;

    public List<SystemReport> getAllSystemReports() {
        return systemReportMapper.selectList(
                new QueryWrapper<SystemReport>().orderByDesc("report_time")
        );
    }

    public SystemReport getSystemReportById(Long id) {
        SystemReport report = systemReportMapper.selectById(id);
        if (report != null) {
            // Load network interfaces
            List<NetworkInterface> networkInterfaces = networkInterfaceMapper.selectByReportId(id);
            report.setNetworkInterfaces(networkInterfaces);

            // Load DNS servers
            List<DnsServer> dnsServers = dnsServerMapper.selectByReportId(id);
            List<String> dnsServerAddresses = dnsServers.stream()
                    .map(DnsServer::getServerAddress)
                    .collect(Collectors.toList());
            report.setDnsServers(dnsServerAddresses);
        }
        return report;
    }

    public List<SystemReport> getSystemReportsByHostName(String hostName) {
        return systemReportMapper.selectList(
                new LambdaQueryWrapper<SystemReport>()
                        .eq(SystemReport::getHostName, hostName)
                        .orderByDesc(SystemReport::getReportTime)
        );

    }

    public List<SystemReport> getSystemReportsByUserName(String userName) {
        return systemReportMapper.selectList(
                new LambdaQueryWrapper<SystemReport>()
                        .eq(SystemReport::getUserName, userName)
                        .orderByDesc(SystemReport::getReportTime)
        );

    }

    public List<SystemReport> getSystemReportsByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return systemReportMapper.selectList(
                new LambdaQueryWrapper<SystemReport>()
                        .between(SystemReport::getReportTime, startTime, endTime)
                        .orderByDesc(SystemReport::getReportTime)
        );

    }

    @Transactional
    public SystemReportResponse createSystemReport(SystemReportRequest request, String clientIp, String userAgent) {
        // Create main report
        SystemReport systemReport = new SystemReport();
        systemReport.setReportTime(request.getReportTime());
        systemReport.setClientStartTime(request.getClientStartTime());
        systemReport.setServerReceiveTime(LocalDateTime.now());

        // System info
        systemReport.setOsName(request.getOsName());
        systemReport.setOsVersion(request.getOsVersion());
        systemReport.setHostName(request.getHostName());
        systemReport.setUserName(request.getUserName());
        systemReport.setSystemArchitecture(request.getSystemArchitecture());

        // Hardware info
        systemReport.setCpuModel(request.getCpuModel());
        systemReport.setCpuCores(request.getCpuCores());
        systemReport.setTotalMemory(request.getTotalMemory());
        systemReport.setFreeMemory(request.getFreeMemory());
        systemReport.setTotalDiskSpace(request.getTotalDiskSpace());
        systemReport.setFreeDiskSpace(request.getFreeDiskSpace());

        // Network info
        systemReport.setDefaultGateway(request.getDefaultGateway());
        systemReport.setIsConnected(request.getIsConnected());
        systemReport.setPingLatency(request.getPingLatency());

        // Client tracking
        systemReport.setClientIp(clientIp);
        systemReport.setUserAgent(userAgent);

        // Save main report
        systemReportMapper.insert(systemReport);
        Long reportId = systemReport.getId();

        // Save network interfaces
        if (request.getNetworkInterfaces() != null) {
            for (NetworkInterfaceDTO nicDto : request.getNetworkInterfaces()) {
                NetworkInterface nic = new NetworkInterface();
                nic.setReportId(reportId);
                nic.setName(nicDto.getName());
                nic.setIpAddress(nicDto.getIpAddress());
                nic.setMacAddress(nicDto.getMacAddress());
                networkInterfaceMapper.insert(nic);
            }
        }

        // Save DNS servers
        if (request.getDnsServers() != null) {
            for (String dnsServerAddress : request.getDnsServers()) {
                DnsServer dnsServer = new DnsServer();
                dnsServer.setReportId(reportId);
                dnsServer.setServerAddress(dnsServerAddress);
                dnsServerMapper.insert(dnsServer);
            }
        }

        return new SystemReportResponse(
            reportId,
            systemReport.getServerReceiveTime(),
            "System report successfully received and processed"
        );
    }

    @Transactional
    public boolean updateSystemReport(SystemReport systemReport) {
        Long reportId = systemReport.getId();
        if (reportId == null) {
            return false;
        }

        // Update main report
        int rows = systemReportMapper.updateById(systemReport);
        if (rows == 0) {
            return false;
        }

        // Update network interfaces
        if (systemReport.getNetworkInterfaces() != null) {
            // Delete existing
            networkInterfaceMapper.deleteByReportId(reportId);

            // Insert new ones
            for (NetworkInterface nic : systemReport.getNetworkInterfaces()) {
                nic.setReportId(reportId);
                networkInterfaceMapper.insert(nic);
            }
        }

        // Update DNS servers
        if (systemReport.getDnsServers() != null) {
            // Delete existing
            dnsServerMapper.deleteByReportId(reportId);

            // Insert new ones
            for (String dnsServerAddress : systemReport.getDnsServers()) {
                DnsServer dnsServer = new DnsServer();
                dnsServer.setReportId(reportId);
                dnsServer.setServerAddress(dnsServerAddress);
                dnsServerMapper.insert(dnsServer);
            }
        }

        return true;
    }

    @Transactional
    public boolean deleteSystemReport(Long id) {
        // Delete related data first
        networkInterfaceMapper.deleteByReportId(id);
        dnsServerMapper.deleteByReportId(id);

        // Delete main report
        int rows = systemReportMapper.deleteById(id);
        return rows > 0;
    }
}