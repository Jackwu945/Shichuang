package src.main.java.com.cherrysigma.practise.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import src.main.java.com.cherrysigma.practise.entity.CodeExecution;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface CodeExecutionMapper extends BaseMapper<CodeExecution> {
    // insert
    int insert(CodeExecution codeExecution);
    List<CodeExecution> selectAllSubmissions();
    // Or with filtering options:
    List<CodeExecution> selectSubmissionsByCondition(Map<String, Object> params);
}