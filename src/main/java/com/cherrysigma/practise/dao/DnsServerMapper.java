package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.DnsServer;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface DnsServerMapper {

    @Select("SELECT * FROM dns_servers WHERE report_id = #{reportId}")
    List<DnsServer> selectByReportId(@Param("reportId") Long reportId);

    @Insert("INSERT INTO dns_servers (report_id, server_address) " +
            "VALUES (#{reportId}, #{serverAddress})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DnsServer dnsServer);

    @Delete("DELETE FROM dns_servers WHERE report_id = #{reportId}")
    int deleteByReportId(@Param("reportId") Long reportId);
}