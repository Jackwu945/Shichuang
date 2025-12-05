package src.main.java.com.cherrysigma.practise.dao;

import src.main.java.com.cherrysigma.practise.entity.NetworkInterface;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface NetworkInterfaceMapper {

    @Select("SELECT * FROM network_interfaces WHERE report_id = #{reportId}")
    List<NetworkInterface> selectByReportId(@Param("reportId") Long reportId);

    @Insert("INSERT INTO network_interfaces (report_id, name, ip_address, mac_address) " +
            "VALUES (#{reportId}, #{name}, #{ipAddress}, #{macAddress})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(NetworkInterface networkInterface);

    @Delete("DELETE FROM network_interfaces WHERE report_id = #{reportId}")
    int deleteByReportId(@Param("reportId") Long reportId);
}