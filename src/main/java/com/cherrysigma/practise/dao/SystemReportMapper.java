package src.main.java.com.cherrysigma.practise.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import src.main.java.com.cherrysigma.practise.entity.SystemReport;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SystemReportMapper extends BaseMapper<SystemReport> {
    // 自定义方法可以保留，但内置方法无需额外定义
}